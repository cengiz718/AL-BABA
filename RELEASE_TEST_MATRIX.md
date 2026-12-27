# Kaşifci — Release Test Matrix

This checklist is the manual release gate for the Android phone/tablet and Android TV builds. CI unit tests and lint do not replace these checks.

## Test environments

Record device model, Android version, screen size, app version, build commit, date, and tester for every run.

- [ ] Android phone, touch input
- [ ] Android tablet, touch input and large-screen layout
- [ ] Android TV / Mi Box, D-pad remote only
- [ ] Low-memory device or constrained emulator profile
- [ ] Offline mode with Wi-Fi and mobile data disabled

## Install, launch, and lifecycle

- [ ] Fresh install completes without package or signature errors.
- [ ] App launches to the home screen without a blank screen, crash, or blocking loading state.
- [ ] Background/foreground transition preserves the selected child and progress.
- [ ] Process restart restores saved local progress.
- [ ] Back navigation returns to the expected parent screen and does not unexpectedly exit a game.
- [ ] Repeated screen changes do not cause audio playback to overlap or leak.

## Learning and progress

- [ ] Every home-screen game opens and accepts its intended input.
- [ ] Correct and incorrect answers produce clear, age-appropriate feedback.
- [ ] Each completed activity records the expected skill attempt and progress.
- [ ] Adaptive recommendations update from recorded attempts and remain usable offline.
- [ ] Daily usage limit stops child activity at the configured threshold.
- [ ] Parent verification is required before changing protected settings or resetting progress.
- [ ] Reset affects only the selected child profile.
- [ ] Switching between child profiles never mixes their progress, settings, or reports.

## Audio and accessibility

- [ ] Turkish TTS availability is detected accurately.
- [ ] If Turkish TTS is unavailable, the app communicates the limitation rather than silently speaking with an unrelated voice.
- [ ] Question and answer-choice narration works in each supported game.
- [ ] Sound and voice toggles work independently and persist after restart.
- [ ] Screen-reader labels are meaningful and do not duplicate visible text unnecessarily.
- [ ] Text remains readable at supported display sizes and system font scales.

## Android TV / Mi Box remote

- [ ] Every interactive control can be reached with D-pad Up/Down/Left/Right.
- [ ] Focus is always visible and has sufficient contrast.
- [ ] OK/Enter activates the focused control exactly once.
- [ ] Back returns to the previous screen or closes the active dialog safely.
- [ ] Focus order is logical and does not become trapped.
- [ ] No essential action requires touch, swipe, long-press, or a mouse.
- [ ] Dialogs and game layouts remain inside the TV safe area at common 720p and 1080p resolutions.
- [ ] The Leanback launcher entry and banner appear correctly.

## Offline, privacy, and reliability

- [ ] Core games, curriculum, progress, and parent reports work with all network connections disabled.
- [ ] No account, cloud service, or API key is required for core learning.
- [ ] No child personal data is sent to an external service.
- [ ] App remains usable after repeated game entry/exit and a 30-minute session.
- [ ] No crash, ANR, audio resource leak, or unbounded memory growth is observed.

## Localization and content

- [ ] Turkish is the complete default experience.
- [ ] Every non-Turkish locale is checked screen-by-screen; do not advertise a language as fully supported while curriculum questions, game prompts, or reports remain Turkish-only.
- [ ] TTS language behavior matches the selected language or clearly reports unavailable voice support.
- [ ] Questions are age-appropriate, fact-checked, and free of duplicate/ambiguous answer keys.

## Legal and release packaging

- [ ] Every shipped image, font, sound, and icon has a source, version, license, and attribution record where required.
- [ ] Unverified raster images are replaced or supported by documented rights evidence.
- [ ] Release keystore ownership, alias, and backup are confirmed by the project owner.
- [ ] Signed release APK is built and its signing certificate fingerprint is recorded.
- [ ] Upgrade install over the previous signed release succeeds without losing local progress.
- [ ] Final APK version, package ID, checksum, and release notes are recorded.

## Sign-off

A release is blocked until all applicable checks above pass and evidence is attached to the release review. Mark failed, not-tested, and not-applicable items explicitly; never infer device validation from CI success.
