Vanished Dungeon을 기반으로 모딩할 때 바꾸길 권장하는 것들입니다.

## 이름과 버전

루트 [build.gradle](/build.gradle)에 있습니다:

- `appName`: 플레이어에게 보이는 이름입니다.
- `appPackageName`: 앱 ID입니다. Android와 iOS는 이 값으로 앱을 구분하고, 데스크탑은 이 값과 `appName`으로 세이브 폴더를 정합니다.
- `appVersionCode`: 내부 버전 번호입니다. 릴리스마다 올리세요.
- `appVersionName`: 플레이어에게 보이는 버전입니다.

앱 ID를 바꿀 때 코드의 Java 패키지 이름까지 바꿀 필요는 없습니다. 패키지 이름도 바꾸고 싶다면 `tools/rename-package.sh`를 실행하세요. 이 경우 기존 세이브는 열리지 않습니다.

## 버전 코드

릴리스한 뒤에는 번호를 낮추면 안 되고 올리기만 해야 합니다. 업데이트 확인은 설치된 번호 이하의 릴리스를 무시하고, Google Play는 이미 올린 번호 이하의 빌드를 받지 않습니다.

첫 릴리스 전이라면 번호를 낮출 수 있습니다. 다만 게임이 세이브와 랭킹의 버전 번호를 옛 Shattered 버전 번호와 비교하므로, 이 코드를 먼저 지워야 합니다. 그대로 낮추면 새로 만든 세이브도 오래된 세이브로 처리되어 열리지 않습니다. 상수는 [ShatteredPixelDungeon.java](/core/src/main/java/dev/catailog/vanisheddungeon/ShatteredPixelDungeon.java) 맨 위에 있고, 여기서 씁니다:

- [GamesInProgress.java](/core/src/main/java/dev/catailog/vanisheddungeon/GamesInProgress.java), [Level.java](/core/src/main/java/dev/catailog/vanisheddungeon/levels/Level.java): `v3_1_1`보다 오래된 세이브를 거부합니다.
- [Rankings.java](/core/src/main/java/dev/catailog/vanisheddungeon/Rankings.java), [WndScoreBreakdown.java](/core/src/main/java/dev/catailog/vanisheddungeon/windows/WndScoreBreakdown.java): `v1_2_3`까지 옛 점수 공식을 씁니다.
- [WelcomeScene.java](/core/src/main/java/dev/catailog/vanisheddungeon/scenes/WelcomeScene.java): `LATEST_UPDATE`로 비교합니다.

## 아이콘과 타이틀 화면

- 타이틀 그림과 글로우 레이어: [banners.png](/core/src/main/assets/interfaces/banners.png)
- 앱 아이콘: [Android debug](/android/src/debug/res), [Android release](/android/src/main/res), [데스크탑](/desktop/src/main/assets/icons), [iOS](/ios/assets/Assets.xcassets)

## 크레딧과 후원

크레딧은 [AboutScene.java](/core/src/main/java/dev/catailog/vanisheddungeon/scenes/AboutScene.java)에 있습니다. 타이틀 화면의 후원 버튼은 [SupporterScene.java](/core/src/main/java/dev/catailog/vanisheddungeon/scenes/SupporterScene.java)를 열고, 링크는 `SUPPORT_PAGE`와 `SPD_PAGE`입니다. 이 버튼은 GitHub 빌드에만 나옵니다. Google이 Patreon을 언급한 앱을 내린 적이 있으니(제 경험이 아니라 Shattered Pixel Dungeon 문서의 내용입니다), 스토어 빌드에는 외부 후원 링크를 넣지 마세요.

기존 크레딧은 지우지 마세요(GPLv3). 위치는 옮겨도 됩니다.

필수는 아니지만, 제 [후원 링크](https://litt.ly/catailog)도 함께 남겨 주시면 감사하겠습니다.

참고) Shattered Pixel Dungeon의 후원 링크: [Patreon](https://www.patreon.com/ShatteredPixel)

## 메일 버튼

플레이어에게서 버그 신고와 의견을 받으려고 넣은 버튼입니다. 타이틀 화면의 벌레 아이콘을 누르면 메일 초안이 열립니다. [ContactMail.java](/core/src/main/java/dev/catailog/vanisheddungeon/utils/ContactMail.java)의 `ADDRESS`를 자기 주소로 바꾸세요. 층 생성 실패 창의 보고도 이 주소로 갑니다.

버튼이 필요 없다면 [TitleScene.java](/core/src/main/java/dev/catailog/vanisheddungeon/scenes/TitleScene.java)에서 `btnFeedback`을 쓰는 코드를 지우고, `btnDebug`의 위치 `btnFeedback.right()`를 `insets.left`로 바꾸세요. `ContactMail.java`는 층 생성 실패 창이 쓰므로 남겨 두세요.

## 업데이트 알림

플레이어가 업데이트 확인을 켜 두면 게임이 최대 한 시간에 한 번 GitHub에 새 릴리스를 물어봅니다. 서버를 직접 운영할 필요 없이 GitHub 릴리스만 올리면 됩니다. 자기 저장소를 쓰려면 [GitHubUpdates.java](/services/updates/githubUpdates/src/main/java/dev/catailog/vanisheddungeon/services/updates/GitHubUpdates.java)의 URL을 바꾸세요.

릴리스 본문은 이런 모양이어야 합니다. `---` 앞에는 빈 줄이 있어야 하고, 마지막 줄의 번호는 그 빌드의 `appVersionCode`입니다:

```
[en]
- Added a new dungeon
- Fixed bugs

[ko]
- 새 던전 추가
- 버그 수정

---

internal version number: 2
```

이 본문으로 이름이 `0.2.0`인 릴리스를 올리면, 번호가 2보다 낮은 게임을 켠 플레이어는 이렇게 만납니다:

1. 타이틀 화면에 업데이트 버튼이 나타납니다.
2. 버튼을 누르면 제목이 `업데이트: 0.2.0`이고 내용이 플레이어 언어 부분인 창이 열립니다.
3. 창의 업데이트 버튼을 누르면 GitHub 릴리스 페이지가 열립니다.

`[en]`, `[ko]`처럼 `Languages.java`의 언어 코드를 쓰세요. 플레이어의 언어가 없으면 영어 부분이, 영어도 없으면 첫 언어가 보입니다. 언어 코드 줄이 없으면 모두가 `---` 위 내용 전체를 봅니다.

릴리스를 pre-release로 표시하면 베타가 됩니다. 베타 업데이트를 켠 플레이어만 받고, 설치한 버전 이름에 `BETA`나 `RC`가 있으면 기본으로 켜져 있습니다.

스토어 빌드는 스토어가 업데이트하므로, 이 알림이 나오면 안 됩니다. `-Pchannel=play`나 `-Pchannel=steam`으로 빌드하면 `githubUpdates`가 `debugUpdates`로 바뀌어 GitHub에 묻지 않고, 업데이트 버튼과 후원 버튼도 나오지 않습니다(루트 [build.gradle](/build.gradle)의 `appUpdatesModule`).

## 번역

게임은 시스템 언어를 따라가고, 지원하지 않는 언어면 기본 언어인 영어로 나옵니다. 지원 언어는 영어와 한국어입니다. 고른 언어에 없는 문구는 영어로 나오고, 영어에도 없으면 `TEXT MISSING`으로 나옵니다.

언어를 추가하려면:

- [Languages.java](/core/src/main/java/dev/catailog/vanisheddungeon/messages/Languages.java)에 추가합니다.
- [WndSettings.java](/core/src/main/java/dev/catailog/vanisheddungeon/windows/WndSettings.java)의 `LangsTab` 목록에 추가합니다.
- [messages 폴더](/core/src/main/assets/messages)에 언어 코드가 붙은 `.properties` 파일을 추가합니다. 예: 언어 코드가 `en`이면 `actors_en.properties`

지울 때는 반대로 하고, `Languages.KOREAN`처럼 그 언어를 직접 쓰는 코드도 함께 고치세요. 언어 선택 자체를 없애려면 `WndSettings.java`의 `addTab( langsTab, langs );`도 지우세요.

기본 언어를 다른 언어로 바꾸려면 언어 코드 없는 파일(`actors.properties`)을 지우고, 그 언어 파일에서 언어 코드를 떼세요(`actors_ko.properties`를 `actors.properties`로). 이후 코드는 그 언어를 여전히 `Languages.ENGLISH`로 부릅니다. 그러니 `Languages.ENGLISH`를 쓰는 곳을 찾아 맞게 고치세요.
