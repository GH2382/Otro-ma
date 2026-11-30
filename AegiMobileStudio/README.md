# AegiMobile Studio — Android foundation

Native Android Studio/Gradle project (Kotlin + Jetpack Compose), not an HTML-only page.

## Build
Requires Android Studio, JDK 17 and Android SDK Platform 35.
Open this folder in Android Studio, sync Gradle, then use Build > Build APK(s).

## Working in this foundation
- Project hub, open ASS/SRT through Android Storage Access Framework.
- ASS/SRT event parsing (including dialogue text containing commas and files with >400 events).
- Local autosave and recent-project recovery.
- Event list and line editor, duplicate/comment/delete.
- Basic style fields and save/copy.
- Basic D-pad edits of existing or inserted \pos tags.
- Export action is only visible inside an open project.

## Not yet complete — do not mistake this for the final specification
The uploaded Aegisub repository is a desktop C++/wxWidgets project. It is preserved in vendor/,
but is not itself an Android library. This first Android foundation does NOT yet contain:
- Native libass rendering/video overlay or verified pixel-perfect Aegisub output.
- Real audio playback, waveform/spectrogram, or media auto-pairing.
- Lua runtime and Aegisub Automation 4 API/dialog compatibility.
- Elastic draggable karaoke syllable blocks and automatic \k recompilation.
- Imported font-directory handling and square color picker with persistent 10-color history.
- Continuous analog joystick acceleration, full \move editing, full event-grid operations.
These require native porting/integration and compatibility tests. No APK has been built or tested in this environment.
