Things I recommend changing when modding Vanished Dungeon.

## Name and version

These are in the root [build.gradle](/build.gradle):

- `appName`: the name players see.
- `appPackageName`: the app's ID. Android and iOS use it to tell apps apart, and desktop uses it with `appName` for the save folder.
- `appVersionCode`: the internal version number. Raise it with every release.
- `appVersionName`: the version players see.

Changing the app ID doesn't require renaming the Java packages. If you want to rename them too, run `tools/rename-package.sh`. Existing saves won't open after that.

## Version code

After a release, never lower the number, only raise it. The update check ignores releases at or below the installed number, and Google Play won't accept a build at or below a number you've already uploaded.

You can lower it before your first release, but the game compares save and ranking versions to old Shattered version numbers, so remove those checks first. If you just lower it, even new saves count as too old and won't open. The constants are at the top of [ShatteredPixelDungeon.java](/core/src/main/java/dev/catailog/vanisheddungeon/ShatteredPixelDungeon.java), and they're used in:

- [GamesInProgress.java](/core/src/main/java/dev/catailog/vanisheddungeon/GamesInProgress.java) and [Level.java](/core/src/main/java/dev/catailog/vanisheddungeon/levels/Level.java): refuse saves older than `v3_1_1`.
- [Rankings.java](/core/src/main/java/dev/catailog/vanisheddungeon/Rankings.java) and [WndScoreBreakdown.java](/core/src/main/java/dev/catailog/vanisheddungeon/windows/WndScoreBreakdown.java): use the old score formula up to `v1_2_3`.
- [WelcomeScene.java](/core/src/main/java/dev/catailog/vanisheddungeon/scenes/WelcomeScene.java): compares through `LATEST_UPDATE`.

## Icon and title screen

- Title graphic and its glow layer: [banners.png](/core/src/main/assets/interfaces/banners.png)
- App icons: [Android debug](/android/src/debug/res), [Android release](/android/src/main/res), [desktop](/desktop/src/main/assets/icons), [iOS](/ios/assets/Assets.xcassets)

## Credits and support

Credits are in [AboutScene.java](/core/src/main/java/dev/catailog/vanisheddungeon/scenes/AboutScene.java). The support button on the title screen opens [SupporterScene.java](/core/src/main/java/dev/catailog/vanisheddungeon/scenes/SupporterScene.java), where the links are `SUPPORT_PAGE` and `SPD_PAGE`. It only appears in GitHub builds. Google has removed apps that mention Patreon (this comes from Shattered Pixel Dungeon's docs, not my own experience), so keep outside support links out of store builds.

Don't remove existing credits (GPLv3). You can move them around.

Not required, but I'd appreciate it if you kept my [support link](https://litt.ly/catailog) too.

For reference, Shattered Pixel Dungeon's support link: [Patreon](https://www.patreon.com/ShatteredPixel)

## Mail button

I added this button so players can send me bug reports and feedback. The bug icon on the title screen opens a mail draft. Change `ADDRESS` in [ContactMail.java](/core/src/main/java/dev/catailog/vanisheddungeon/utils/ContactMail.java) to your own. Reports from the level generation failure window go to this address too.

If you don't need the button, remove the code that uses `btnFeedback` from [TitleScene.java](/core/src/main/java/dev/catailog/vanisheddungeon/scenes/TitleScene.java), and change `btnFeedback.right()` in the position of `btnDebug` to `insets.left`. Keep `ContactMail.java`, since the level generation failure window uses it.

## Update notification

If the player has update checks on, the game asks GitHub for new releases, at most once an hour. You don't need to run a server, just publish GitHub releases. To use your own repository, change the URL in [GitHubUpdates.java](/services/updates/githubUpdates/src/main/java/dev/catailog/vanisheddungeon/services/updates/GitHubUpdates.java).

The release body has to look like this. There must be a blank line before `---`, and the number on the last line is that build's `appVersionCode`:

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

If you publish this as a release named `0.2.0`, a player whose game has a lower number sees this:

1. An update button appears on the title screen.
2. Pressing it opens a window titled `Update: 0.2.0`, showing the part in the player's language.
3. Pressing the window's update button opens the GitHub release page.

Use the language codes from `Languages.java`, like `[en]` and `[ko]`. If the player's language is missing, the English part shows, and if that's missing too, the first language shows. Without any language code lines, everyone sees everything above `---`.

Mark a release as a pre-release to make it a beta. Only players with beta updates on will get it, and that's on by default if the installed version name contains `BETA` or `RC`.

Stores update their builds themselves, so this notification shouldn't appear in store builds. Building with `-Pchannel=play` or `-Pchannel=steam` swaps `githubUpdates` for `debugUpdates`, so the game doesn't ask GitHub and leaves out the update and support buttons (`appUpdatesModule` in the root [build.gradle](/build.gradle)).

## Translations

The game follows the system language, and falls back to English, the default language, if that language isn't supported. The supported languages are English and Korean. Text missing from the chosen language shows in English, and text missing from English too shows as `TEXT MISSING`.

To add a language:

- Add it to [Languages.java](/core/src/main/java/dev/catailog/vanisheddungeon/messages/Languages.java).
- Add it to the `LangsTab` list in [WndSettings.java](/core/src/main/java/dev/catailog/vanisheddungeon/windows/WndSettings.java).
- Add `.properties` files with its language code to the [messages folders](/core/src/main/assets/messages). For example, for the code `en`: `actors_en.properties`

To remove a language, do the reverse, and also fix the code that uses that language directly, like `Languages.KOREAN`. To remove the language picker, also remove `addTab( langsTab, langs );` from `WndSettings.java`.

To change the default language, remove the files without a language code (`actors.properties`) and take the code off that language's files (`actors_ko.properties` becomes `actors.properties`). The code still calls that language `Languages.ENGLISH` afterward, so find where `Languages.ENGLISH` is used and adjust it.
