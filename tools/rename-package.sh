#!/usr/bin/env bash
#
# Rename the game's Java package across every module.
#
#   bash tools/rename-package.sh <old.package> <new.package>
#
# example:
#   bash tools/rename-package.sh dev.catailog.vanisheddungeon com.example.mygame
#
# updates: all .java (package / import / string literals), build.gradle appPackageName,
#          android namespace, desktop and ios main classes, proguard -keepnames wildcard,
#          and moves the source directories.
# leaves alone: engine (com.watabou.*), README store links, license headers.
# note: existing save / rankings / badges files will not load after a package rename.
#
# revert with: git checkout . && git clean -fd

set -euo pipefail

OLD="${1:?usage: rename-package.sh <old.package> <new.package>}"
NEW="${2:?usage: rename-package.sh <old.package> <new.package>}"

cd "$(git rev-parse --show-toplevel)"

OLD_PATH="${OLD//.//}"
NEW_PATH="${NEW//.//}"
OLD_RE="${OLD//./\\.}"

# proguard는 전체 패키지 말고 2단계 와일드카드(com.foo.**)로 유지함
OLD_PG="$(echo "$OLD" | cut -d. -f1-2)"
NEW_PG="$(echo "$NEW" | cut -d. -f1-2)"

echo ">> $OLD  ->  $NEW"

echo ">> rewriting java / gradle files"
mapfile -t FILES < <(git grep -l -F "$OLD" -- '*.java' '*.gradle' || true)
if [ "${#FILES[@]}" -gt 0 ]; then
	printf '%s\0' "${FILES[@]}" | xargs -0 sed -i "s/${OLD_RE}/${NEW}/g"
	echo "   ${#FILES[@]} files"
fi

if grep -q "${OLD_PG//./\\.}\.\*\*" android/proguard-rules.pro; then
	sed -i "s/${OLD_PG//./\\.}\.\*\*/${NEW_PG}.**/" android/proguard-rules.pro
	echo ">> proguard wildcard: ${OLD_PG}.** -> ${NEW_PG}.**"
fi

echo ">> moving source directories"
while IFS= read -r d; do
	root="${d%/${OLD_PATH}}"
	mkdir -p "$root/$(dirname "$NEW_PATH")"
	git mv "$d" "$root/$NEW_PATH"
	echo "   $d -> $root/$NEW_PATH"
	# 비게 된 옛 상위 폴더 정리
	p="$root/$(dirname "$OLD_PATH")"
	while [ "$p" != "$root" ] && [ -d "$p" ] && [ -z "$(ls -A "$p")" ]; do
		rmdir "$p"
		p="$(dirname "$p")"
	done
done < <(find . -type d -path "*/${OLD_PATH}" -not -path "*/build/*" -not -path "*/.git/*")

echo
echo ">> verifying nothing was missed"
LEFT="$(git grep -n -i -F "$OLD" -- ':!README.md' || true)"
if [ -n "$LEFT" ]; then
	echo "!! still contains the old package (review by hand):"
	echo "$LEFT"
else
	echo "   clean (README.md store links are intentionally left)"
fi
STRAY_DIRS="$(find . -type d -path "*/${OLD_PATH%/*}" -not -path "*/build/*" -not -path "*/.git/*" -empty || true)"
[ -n "$STRAY_DIRS" ] && echo "!! empty leftover dirs:" && echo "$STRAY_DIRS"

echo
echo ">> next:"
echo "   ./gradlew clean :desktop:classes                 # verify compile"
echo "   git grep -i '${OLD%%.*}'                          # eyeball remaining hits"
echo "   README.md store links and spotless/license-header.txt: by hand if wanted"
