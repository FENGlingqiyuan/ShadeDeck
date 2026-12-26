# ShadeDeck (幕控台) v1.1.0

[简体中文](README.md) | **English**

**No root required. Run multiple real Android apps in a self-built interactive control deck.**

ShadeDeck uses Shizuku to start a shell-side service and creates an independent **TRUSTED virtual display** for every selected app. Each live app surface is composited by SurfaceFlinger directly into a card; single-finger touches are injected back into the matching virtual display. It is not a screenshot carousel, and it is not a system freeform window or split-screen mode.

**GitHub repository:** https://github.com/639469715/ShadeDeck  
**Release / downloads:** https://github.com/639469715/ShadeDeck/releases

![ShadeDeck running on an Android 16 emulator](docs/screenshots/overview.png)

> Real emulator screenshots from Android 16 (API 36): six apps running at once, 4-grid, 6-grid, single-app fill mode with focus chips, and the ShadeDeck tile in the system Quick Settings shade.

### What's new in v1.1.0

- **Soft-keyboard fix inside virtual displays:** the deck's `DeckActivity` window is now `FLAG_NOT_FOCUSABLE`: it still receives every touch, but a real touch on the mirrored card no longer pulls system window/IME focus back to the main display. v1.0.0's failure was reproduced (keyboard opens, one letter closes it); v1.1.0 kept the keyboard up while typing `qweer` on an Android 15 emulator with per-display focus enabled. Install over v1.0.0.
- **True fullscreen mode:** a new **全屏 (Fullscreen)** button in the deck footer, plus a green fullscreen button on every card in Organize mode. The same virtual display fills the whole phone screen while ShadeDeck keeps controlling it in the background; this does not bring the real app to the phone's main screen.
- **Draggable semi-transparent handle:** in fullscreen a small round handle sits near the right edge. **Tap = exit fullscreen.** **Hold for about 0.3 s, then drag** to reposition it; release saves the position and the next fullscreen session reuses it. System Back goes to the focused virtual app (for example it hides the guest keyboard), so exit fullscreen by tapping the handle.
- **Fill is not fullscreen:** “铺满 · 单屏” fills only the deck's content area; “全屏” fills the whole display and hides the deck chrome plus system bars.

---

## 1. Read this first: what ShadeDeck is — and what it is not

**ShadeDeck is a Quick Settings tile that opens an independent control deck. It does not embed interactive app cards inside the system notification shade or the native Quick Settings panel.**

Why not?

- The notification shade and Quick Settings panel belong to `SystemUI`, a platform-signed, privileged system component. There is no supported public API for a normal APK to add arbitrary live views to it.
- Shizuku gives a normal app **shell (uid 2000) privileges**, not a platform signature. It can create trusted virtual displays, launch apps on them and inject input, but it cannot change SystemUI's layout.
- Embedding real interactive third-party apps inside the stock panel would require a modified ROM/SystemUI, root or LSPosed — which contradicts the “no root” requirement.

What this release does provide:

**Quick Settings tile → tap → full control deck → real, running, single-finger-touchable app virtual displays.**

The hosted apps keep running in the background after the deck is hidden. Tap the tile or the persistent notification to return to the deck.

> **In-app UI language:** the v1.1.0 APK has a Simplified Chinese interface. This guide translates the visible Chinese button names in parentheses so English readers can follow along.

---

## 2. Download

| File | What it is |
|---|---|
| [ShadeDeck-v1.1.0.apk](dist/ShadeDeck-v1.1.0.apk) | Current Android APK (versionCode 2), v3-signed. Installs over v1.0.0. Requires Android 14 or newer. |
| [ShadeDeck v1.1.0 source archive](dist/源码ShadeDeck-v1.1.0-source.zip) | Current source code, build script, Shizuku helper jars, screenshots and documentation. |
| [ShadeDeck-v1.0.0.apk](dist/ShadeDeck-v1.0.0.apk) / [v1.0.0 source](dist/源码ShadeDeck-v1.0.0-source.zip) | Historical first release. |

The repository also contains the files under [`dist/`](dist/).

**Runtime prerequisite:** install the official [Shizuku](https://github.com/RikkaApps/Shizuku/releases) app (v13.6.0 was used for testing). Shizuku is a separate third-party app and is not bundled in this repository.

SHA-256 checksums:

```text
ShadeDeck-v1.1.0.apk (use the hash of the final asset published on the release page)
D352C6E8603C5A2A74A6D1A9FCEF6550A221698696B77C91FE48EA6665B5FD06

Shizuku v13.6.0 official release APK (verify after downloading from RikkaApps/Shizuku)
6E273AB0E991C4E79BC8B1BBB9B9DD739CCAC1A8712A541A214078886B7B790F
```

APK metadata:

```text
package      com.shadedeck.app
versionName  1.1.0 (versionCode 2)
minSdk       34  (Android 14)
targetSdk    36  (Android 16)
compileSdk   35
signing      self-signed local certificate, CN=ShadeDeck, O=ShadeDeck, C=CN (RSA-2048)
cert SHA-256 03526cc2acd4b5c7e9fc71dda8d9cf1e04fa39eaa5e7ed66cf4b6c6a49c9839d
```

Android 15 and 16 are recommended. Android 14 is the minimum SDK. No physical Android 14/15 phone was available for testing.

---

## 3. Requirements

- An Android 14+ phone (Android 15/16 recommended).
- [Shizuku](https://github.com/RikkaApps/Shizuku/releases) installed and started.
- Wireless debugging or ADB access to start Shizuku after each reboot.
- Notification permission for ShadeDeck if you want the persistent “running in background” notification and its shortcut.
- No root, no unlocked bootloader and no custom ROM.

> **Device compatibility caveat:** development and testing were done on an Android 16 AOSP x86_64 emulator. A physical vivo/OriginOS phone — the kind of system shown in the original inspiration screenshot — was not available. OEM battery managers, auto-start restrictions, virtual-display behavior and background-launch policies may differ by device. You may need to allow background activity / disable battery optimization for Shizuku and ShadeDeck.

---

## 4. Installation and first-time setup

### Step 1 — Install the apps

1. Download and install the official Shizuku app from [RikkaApps/Shizuku Releases](https://github.com/RikkaApps/Shizuku/releases).
2. Install [ShadeDeck-v1.1.0.apk](dist/ShadeDeck-v1.1.0.apk). You may need to allow installation from your browser/file manager.
3. Allow notifications for ShadeDeck when prompted (recommended).

### Step 2 — Start Shizuku

Shizuku must be started again after every phone reboot. Open Shizuku and follow its guide for either:

- **Wireless debugging (Android 11+):** enable Developer options → Wireless debugging, pair/start as instructed by Shizuku; or
- **ADB from a computer:** run the command Shizuku shows on its main screen.

Once Shizuku reports that it is running, continue below.

### Step 3 — Authorize ShadeDeck

1. Open **幕控台 (ShadeDeck)**.
2. In the **连接 (Connection)** card, wait until the status changes to a state where the button reads **授权 Shizuku (Grant Shizuku permission)**.
3. Tap it and choose **Allow all the time / Always allow** in the popup.
4. When connected, the home card shows **Shizuku 已连接 (Shizuku connected)** and **服务已就绪 (service ready)**.

### Step 4 — Add apps

1. Tap **＋ 添加应用 (Add apps)** or an empty dashed card labeled **添加应用 / 添加**.
2. The app picker lists installed apps that have a launcher entry. Search by app name or package name.
3. Tap an app to add it; tap it again to remove it. You can select up to six apps.
4. On the home screen, use the up/down arrows beside each selected app to change its order. This order determines which apps occupy the first slots of the 4-grid.
5. Tap **应用 (Apps)** in the deck footer to reopen the picker at any time.

### Step 5 — Choose a layout

On the home screen or directly at the top of the deck, choose:

- **四格 · 2×2**
- **六格 · 3×2**
- **铺满 · 单屏**

### Step 6 — Put the entry in the top pull-down shade

1. On the home screen, tap **＋ 添加下拉磁贴 (Add Quick Settings tile)** and confirm the system prompt.
2. If your ROM does not show the prompt: open the Quick Settings edit screen, find the **幕控台** tile and drag it into the active tiles area.
3. Pull down Quick Settings and tap **幕控台** to open the deck.
4. Alternatively, tap **启动并打开控制中心 (Start and open the control deck)** on the ShadeDeck home screen, or tap the persistent notification.

> Tested on the emulator by adding the tile with `adb shell cmd statusbar add-tile com.shadedeck.app/.DeckTileService`. The tile appeared in Quick Settings and opened `DeckActivity` when tapped.

---

## 5. Using the control deck

### 5.1 Layouts and background behavior

| Layout | Arrangement | Behavior |
|---|---|---|
| **Four-grid · 2×2** | 2 columns × 2 rows | Shows the first four selected apps. Apps 5 and 6, if selected, keep running in background virtual displays. |
| **Six-grid · 3×2** | 3 columns × 2 rows | Shows six real running apps at once. |
| **Fill · single screen** | One card fills the content area | A focus-chip row appears at the top; tap a chip to choose which app fills the area. Other selected apps keep running in the background. |

“Fill” fills the content area between the header/layout bar and the bottom toolbar. The header and footer remain visible so you can switch layouts or hide the deck at any time. See [fill mode](docs/screenshots/deck-fill.png).

When six apps are selected but the four-grid is active, the last two continue running and appear immediately when you switch to the six-grid. Layout changes use `VirtualDisplay.resize` plus buffer-size alignment instead of destroying the app task, so the current page and scroll position are retained.

> Slots are determined by a global layout preset plus the app order on the home screen. There is no arbitrary per-card drag-and-drop layout editor in v1.1.0.

### 5.2 Interacting with cards

- **Clean mode by default:** a card shows only the app’s own content. ShadeDeck does not cover the app’s toolbar, back arrow, FAB or input fields with its own title bar.
- **Single-finger touch:** taps and swipes are mapped to the virtual display’s coordinate space and injected there. Verified examples:
  - Tapping **ALLOW** on the Contacts permission dialog inside a card dismissed the dialog and moved to the contacts screen.
  - Swiping left inside the Calendar card moved the calendar to the next day.
  - Tapping the green **+ FAB** in the Messaging card opened the new-message recipient screen inside the card.
- **Organize mode:** tap **整理 (Organize)** at the right of the status line. Each card then shows the app name, `‹` (injects the system Back key into that virtual display) and `×` (removes the app). Tap **完成 (Done)** to return to clean mode.
- **`×` removes the app from the deck and runs `am force-stop` on its package.** That also stops the same app’s process/tasks on the main display; it is intentional so tasks cannot escape to the phone’s home screen. App data is not cleared. Add the app again to use it later.
- Organize-mode screenshot: [deck-organize.png](docs/screenshots/deck-organize.png).
- Only **single-finger touch** is implemented. Pinch zoom / multi-touch gestures, an external mouse and hardware-keyboard passthrough are not implemented.

### 5.3 Fullscreen mode and the floating handle

- **Enter fullscreen:** tap **全屏 (Fullscreen)** in the footer (green corner-bracket icon). It fullscreens the current focus app: in **Fill · single screen** this is the app selected by the focus chip; in a grid layout it is the last focused app (to choose a specific grid card, tap **整理 (Organize)** and use the green fullscreen button on that card's header).
- **What it really is:** only the **same virtual display** is resized to the phone-screen aspect ratio and made to fill the deck window; ShadeDeck hides its header, layout row, footer and the system status/navigation bars. The app still runs in its original virtual display, rendered and controlled by ShadeDeck. It is **not** brought to the real main screen as a normal foreground app.
- **Semi-transparent handle:** a small round handle appears near the right edge (default around 56% of screen height).
  - **Tap once:** exit fullscreen and return to the deck.
  - **Hold for about 0.3 seconds, then drag:** move it anywhere on screen (haptic feedback and a short hint are shown). On release the normalized position is saved and reused next time.
  - The handle has a system gesture exclusion rect, so dragging it from a screen edge is not stolen by the Back gesture.
- **Exit paths:** tapping the handle exits fullscreen. If the notification's “stop all” is used while fullscreen, all virtual displays stop and the deck returns to its normal layout. System Back is delivered to the focused virtual app, not to the deck.
- Other hosted apps continue running in their background virtual displays. Exiting fullscreen returns to the previous layout and app page.
- **Fill vs. fullscreen:** `铺满 · 单屏` only enlarges one card inside the deck's content area; `全屏` occupies the entire display and hides the deck chrome and system bars.

### 5.4 Start, hide and stop

- **Start and open control deck (启动并打开控制中心):** enables the running state, starts the foreground service, binds the virtual-display service and opens the deck.
- **Power button at the top-right of the deck:** stops everything. All virtual displays are released, hosted apps are force-stopped, the foreground service is stopped and the deck returns to the home screen. Verified: ShadeDeck virtual display count returns to 0.
- **Hide (收起) at the bottom:** finishes only the deck UI. The foreground service and all virtual displays keep running. While hidden, each virtual display writes to a tiny always-alive 1×1 `ImageReader` placeholder Surface; reopening the deck reconnects it to the `TextureView`. Verified: after hiding, `dumpsys display` still listed ShadeDeck-1…6 and `DeckService` had `isForeground=true`.
- **Wake (唤醒):** re-sends each app’s launch intent to its virtual display. Useful when an app has navigated out of its root screen and its card is black, or when you want to bring the original tasks back to the foreground.
- **Apps (应用):** opens the app picker and returns to the deck after selection.
- **System Back (trade-off of the keyboard fix):** because the deck window is non-focusable so it cannot steal the guest IME's focus, system Back goes to the currently focused virtual app (it usually hides the guest keyboard or navigates back inside the app); it does **not** exit the deck. Use **收起 (Hide)** or the notification to leave the deck; the `‹` button in Organize still injects Back into a specific virtual display. In fullscreen, use the floating handle.

### 5.5 App picker

- Lists installed apps with a launcher entry (ShadeDeck itself is excluded).
- Search by display name or package name.
- Tap to add, tap again to remove; a counter shows `selected / 6`.
- Order in the home screen controls grid-slot order.

---

## 6. How it works

```text
App process (com.shadedeck.app, ordinary app uid)
  MainActivity / AppPickerActivity      setup, authorization, app selection and ordering
  DeckActivity                          control-deck UI, TextureViews, touch coordinate mapping (FLAG_NOT_FOCUSABLE)
  DeckController                        session state, Surface / input / lifecycle orchestration
  DeckService                           foreground service to keep the app process alive
  DeckTileService                       Quick Settings tile entry point
        │  AIDL (IDeckService), Surface transferred directly across Binder
        ▼
Shell process (uid 2000, started by Shizuku bindUserService)
  DeckGuestService
    ├─ DisplayManager.createVirtualDisplay(TRUSTED | OWN_DISPLAY_GROUP |
    │     SUPPORTS_TOUCH | OWN_FOCUS | ROTATES_WITH_CONTENT | PUBLIC | OWN_CONTENT_ONLY)
    ├─ am start -W --display <id> -n package/activity
    ├─ IWindowManager.setDisplayImePolicy(id, LOCAL)
    ├─ InputManagerGlobal.injectInputEvent(MotionEvent/KeyEvent, setDisplayId)
    ├─ hands the Surface directly to VirtualDisplay → SurfaceFlinger → TextureView
    └─ linkToDeath(host Binder); when the host dies, stops hosted apps, releases all displays and exits
```

Key design points:

- **Real virtual displays, not MediaProjection screen capture.** Each app runs its own Activity on a separate `displayId`; the card displays that virtual display’s live Surface.
- **No root.** Relies on Shizuku, which the user installs, starts and authorizes; the shell identity invokes hidden/framework privileged operations instead of exploiting a vulnerability to elevate privileges.
- **Surface-to-texture path.** The output Surface of `VirtualDisplay` is the `SurfaceTexture` behind the card’s `TextureView`. On layout changes, `VirtualDisplay.resize` changes the virtual display to a phone-like logical width (about 400 dp) with the card’s aspect ratio, preserving normal third-party layouts. The app side must call `setDefaultBufferSize` to match the virtual-display output size; otherwise Android draws the externally sized buffer 1:1 and crops it (fixed in this build).
- **Background keep-alive without display leaks.** Hiding the deck reconnects displays to a 1×1 dummy `ImageReader` Surface rather than calling `setSurface(null)` (which caused black/blank output). When the host process dies, `linkToDeath` in the shell process stops hosted apps and releases all displays. Verified: after `am force-stop com.shadedeck.app`, the guest process exited and ShadeDeck virtual display count was 0.
- **Parallel cold starts.** `am start -W` blocks until the guest draws; launches therefore run on a separate thread pool, so a slow app does not block other cards or surface attachments. Six cold apps became ready in about 10 seconds on the emulator, down from 20+ seconds when launched serially.
- **Soft-keyboard focus protection (v1.1.0).** The root cause was not failed key injection: a focusable deck window receives the real touch on the mirrored card and gives system window/IME focus back to the main display, which dismisses the virtual display's local keyboard. The fix adds `FLAG_NOT_FOCUSABLE` to `DeckActivity`: its views still get all touches, but the window no longer competes for focus. `STEAL_TOP_FOCUS_DISABLED`/`FLAG_NO_FOCUS_CHANGE` are **not** used: in our test environment they prevented the virtual display from ever acquiring IME focus, so the keyboard did not appear at all. The trade-off is that system Back goes to the focused virtual app; exit the deck with **收起 (Hide)**.
- **Fullscreen and handle (v1.1.0).** Entering fullscreen does not start another Activity or move the real app to the main screen: the same virtual display is resized to the screen aspect, system bars are hidden and the surface is drawn full-window in a dedicated layer of `DeckActivity`. The translucent handle is a `FloatingHandleView` in the same window (no extra overlay permission); tap exits, hold for 0.3 s then drag saves a normalized position. Exit fullscreen with the handle.
- **Local privacy.** The APK does **not** request the `INTERNET` permission. There are no ads, analytics or uploads. Configuration is stored only in local `SharedPreferences`.
- **App process / shell process split.** `DeckGuestService` runs in a Shizuku-spawned process under uid 2000. It registers a death recipient on a Binder token owned by the app process and also resets stale displays when a fresh host connects.

---

## 7. Known limitations

### 7.1 Gaps versus the original wish

1. **No embedding inside the native system shade.** The native shade contains only the ShadeDeck Quick Settings tile; the tile opens an independent, full-screen control deck. A real in-shade implementation would require root/ROM/SystemUI changes.
2. **No physical vivo/OriginOS or other OEM phone testing.** EMUI/OriginOS/HyperOS etc. may impose stricter background-launch, auto-start, virtual-display or wireless-debugging restrictions. Adjust OS background policies and test on your own device.
3. **Single-finger touch only.** Tap, drag and swipe are implemented and tested. Pinch zoom/rotation, multi-pointer gestures, mouse wheels and physical keyboards are not implemented.
4. **Text input inside virtual displays (fixed in v1.1.0, still to confirm on a vivo phone).** On an Android 15 emulator with per-display focus enabled, v1.0.0 reproduced the reported failure: the keyboard opened, then one letter tap dismissed it. v1.1.0 makes `DeckActivity` non-focusable; typing `qweer` on the guest keyboard kept it visible and the characters appeared in the Messaging recipient field (see 8.1). The stock AOSP emulator has `config_perDisplayFocusEnabled=false` and never shows a non-default display's local IME; our test additionally installed a root/overlay-only RRO to turn that setting on (not part of the APK or release). Please confirm on your vivo device; OEM keyboards/ROMs may differ. Non-keyboard text injection, clipboard and physical-keyboard passthrough are still not implemented.
5. **Not an app clone / dual-app solution.** One package can be added once. `am start --display` may move an existing task into the virtual display instead of creating a separate account/data copy. Single-instance apps may thus leave the main display.
6. **Removing an app or Stop All uses `force-stop`.** This also kills that package’s process/tasks on the main display. Unsaved state in that app may be lost. App data is not deleted.
7. **Background apps keep rendering.** Hidden apps (including slots not shown in the 4-grid) may use CPU/GPU and battery. Remove unneeded apps in Organize mode or use the power button to stop all displays.

### 7.2 Compatibility notes

- No physical phone was available. The v1.0.0 baseline ran on an **Android 16 (API 36) AOSP x86_64 emulator**; the v1.1.0 regression ran on an **Android 15 (API 35) AOSP x86_64 emulator, 1080×2400 at 420 dpi, WHPX, software rendering**. Android 15's stock emulator has per-display focus disabled (local IME does not work), so the keyboard test additionally installed a test RRO that enables `config_perDisplayFocusEnabled` (test-only; not in the APK). Android 14/15 devices should work in theory (SDK checks are made for `OWN_FOCUS` etc.) but were not tested, and neither was OriginOS.
- Third-party apps vary widely:
  - Some apps detect non-default displays, restrict capture/recording, set `FLAG_SECURE` or require a real device / Play Integrity. They may render black, exit, or throw errors.
  - Banking/payment apps, DRM video, some sign-in/QR-code/push/self-update flows may not work.
  - System permission dialogs can be cramped at narrow virtual-display widths; raising the logical width to about 400 dp improved this in testing.
  - The stock legacy AOSP Messaging app showed a one-time “built for an older version of Android” compatibility dialog **on the main display** when first launched on the API 36 virtual display. Very old target-SDK apps may trigger similar system-level prompts; modern apps generally do not.
- Cold-starting some apps can take several seconds per app. Cards show “正在启动 …” (“Starting …”); this is not a freeze. All six cold apps became ready in about 10 seconds on the emulator; avoid switching layouts repeatedly while they are still loading.
- The APK is self-signed for local testing/distribution. It is not a Play Store release and may trigger “unknown app” warnings.

---

## 8. What was actually tested

### 8.1 v1.1.0 keyboard fix, fullscreen and handle (Android 15)

Environment: Windows + Android SDK Platform 35 / Build-Tools 35.0.0; Android 15 (API 35) AOSP x86_64 emulator (`sdk_phone64_x86_64`, 1080×2400 at 420 dpi, WHPX + software rendering); Shizuku v13.6.0 launched by ADB (uid 2000); `ShadeDeck-v1.1.0.apk` (versionCode 2, SHA-256 `D352C6E8603C5A2A74A6D1A9FCEF6550A221698696B77C91FE48EA6665B5FD06`). Date: 2026-12-26.

> The system flag below is emulator-only test scaffolding: stock AOSP has `config_perDisplayFocusEnabled=false`, so API 35 would never show a local IME on a non-default display with either version. To reproduce the user's working virtual-display keyboard, a framework RRO that only flips that boolean to `true` was installed with root for testing. That RRO is not in the APK or any release file.

| Test | Result |
|---|---|
| Reproduce the v1.0.0 keyboard bug (with per-display focus enabled) | Reproduced: tapping the Messaging recipient field showed LatinIME inside the virtual display (`mIsInputViewShown=true`, `mCurTokenDisplayId=10`); one tap on the letter `q` set `mIsInputViewShown=false` and moved `mCurClient` back to the deck window on the main display — keyboard gone |
| v1.1.0 continuous soft-keyboard typing | **Passed:** after focusing the recipient field the keyboard appeared; tapping `q w e e r` showed `qweer` in the input and the keyboard stayed visible. `dumpsys input_method`: `mShowInputRequested=true`, `mIsInputViewShown=true`, `mCurTokenDisplayId=14`, and `mCurClient` was still Messaging on display 14. See [deck-ime.png](docs/screenshots/deck-ime.png) |
| Keyboard-fix regression | Passed: with `FLAG_NOT_FOCUSABLE`, the deck's **全屏** footer button still responded; the guest `+` FAB, recipient field and keyboard keys all received taps; after hiding the keyboard, Back returned to the conversation list |
| Fullscreen | Passed: tapping **全屏** logged `resize key=1 720x1600@288` (the same virtual display, not a new Activity or a main-screen app); status/navigation bars and deck chrome disappeared and Messaging filled the screen. See [deck-fullscreen.png](docs/screenshots/deck-fullscreen.png) |
| Floating handle, default position | Passed: small semi-transparent dark round handle with the collapse icon at the right edge, around 56% of screen height; the white content behind remains visible through it |
| Tap handle = exit fullscreen | Passed: tapping returned to the **铺满 · 单屏** deck with all bars restored; the app was still the same running virtual display |
| Hold then drag | Passed: `input draganddrop 1005 1357 389 838 1000` moved the handle to the new position. See [deck-fullscreen-moved.png](docs/screenshots/deck-fullscreen-moved.png); edge clamping worked |
| Persist handle position | Passed: after dragging, tapping the handle to exit and re-entering with **全屏**, the handle appeared at the same normalized location (~389,838 px); dragging it back to the right edge (~1005,1357 px) produced [deck-fullscreen.png](docs/screenshots/deck-fullscreen.png) |
| System Back (trade-off) | Passed as designed for focus retention: Back went to the focused guest — first it hid the keyboard, next it returned from compose to the conversation list. It did not exit the deck/fullscreen. Use **收起 (Hide)** to leave the deck and tap the handle to leave fullscreen |
| Test-only system changes | None are shipped: the test RRO is not inside the APK or release; the build has only ShadeDeck's own code changes |

Key logs/state:

```text
I/ShadeDeckSvc: display created key=1 id=14 720x1143@288 flags=0x4cc9
I/ShadeDeckSvc: IME policy LOCAL display=14
I/ShadeDeck: session started id=1 display=14 720x1143@288 initialHost=true
I/ShadeDeck: launch finished id=1 ok=true state=RUNNING
I/ShadeDeckSvc: input injection API ready
(after the keyboard opened and q w e e r were tapped)
mCurClient=ClientState{... mUid=10113 ... mSelfReportedDisplayId=14} mCurSeq=56
mCurTokenDisplayId=14
mShowInputRequested=true mLastShowInputRequested=true mShowInputFlags=0x1
mIsInputViewShown=true mStatusIcon=0
I/ShadeDeckSvc: resize key=1 720x1600@288   ← fullscreen still uses key=1, same virtual display
```

### 8.2 v1.0.0 baseline (Android 16, historical)

Environment: Android 16 (API 36) AOSP emulator, 1080×2400, WHPX; ShadeDeck 1.0.0 installed with `adb install -r`; Shizuku v13.6.0 started by ADB (`shizuku_server`, uid 2000); Shizuku permission popup set to “Allow all the time”. Date: 2026-12-17.

| Test | Result |
|---|---|
| APK build, v3 signature verification, installation | Passed (`apksigner verify`, `adb install -r` succeeded) |
| Shizuku guest-service binding | Passed: logs `guest service connected uid=2000`, `ready uid=2000 ctx=com.android.shell` |
| Add 6 apps and create trusted virtual displays | Passed: Calendar, Clock, Contacts, Messaging, Files, Gallery rendered live in six independent displays |
| Six-grid 3×2 | Passed: six real apps on one screen — [deck-six.png](docs/screenshots/deck-six.png) |
| Four-grid + hidden background apps | Passed: four shown, two background; deck text reported “4 displayed · 2 background” — [deck-four.png](docs/screenshots/deck-four.png) |
| Fill mode + focus switch | Passed: Calendar filled the content area while other five stayed in background — [deck-fill.png](docs/screenshots/deck-fill.png) |
| Single-finger touch injection | Passed: tap ALLOW in Contacts card dismissed the permission popup; also verified in six-grid |
| Swipe injection | Passed: swipe left in Calendar card moved to the next day |
| Back-key injection | Passed: in Organize mode, tapping `‹` logged `injectKey display=… code=4 action=0/1 ok=true`; Contacts exited to a black card, recovered with Wake |
| Open a new page from an app card | Passed: tapping the Messaging `+` FAB inside the card opened the recipient input screen |
| Hide deck and keep running | Passed: ShadeDeck-1…6 remained in `dumpsys display`; `DeckService.isForeground=true` |
| Stop all displays | Passed: after the power button, ShadeDeck display count was 0; foreground service stopped; home showed standby |
| Host process crash / force-stop cleanup | Passed: after `am force-stop com.shadedeck.app`, guest process exited and ShadeDeck display count was 0; logs: `host died; cleaning up all screens and exiting`, `resetAll released=6` |
| Quick Settings tile | Passed: tile shown in system Quick Settings; tapping it opened `com.shadedeck.app/.DeckActivity` |
| Parallel cold start timing | Passed: six sessions began launching within ~1.8 s; all were ready in about 10 s |
| Soft keyboard / typing inside virtual display | **Not working in v1.0.0 on this image:** stock API 36 has per-display focus disabled, so the IME view did not show inside the card. Fixed and verified for v1.1.0 under the per-display-focus setup in 8.1 |
| Physical vivo phone / Android 14 device / commercial apps such as WeChat or banking apps | Not tested |

Selected raw log lines from the test run:

```text
I/ShadeDeck: guest service connected uid=2000
I/ShadeDeckSvc: ready uid=2000 ctx=com.android.shell
I/ShadeDeckSvc: display created key=1 id=58 720x1800@288 flags=0x4cc9
I/ShadeDeckSvc: IME policy LOCAL display=58
I/ShadeDeck: session started id=1 display=58 720x1800@288 initialHost=true
...
I/ShadeDeck: launch finished id=1 ok=true state=RUNNING
...
I/ShadeDeckSvc: resize key=1 720x1199@288
I/ShadeDeckSvc: input injection API ready
I/ShadeDeckSvc: injectKey key=3 display=24 code=4 action=0 ok=true
W/ShadeDeckSvc: host died; cleaning up all screens and exiting
I/ShadeDeckSvc: resetAll released=6
```

> 8.2 is the historical v1.0.0 baseline on the Android 16 AOSP emulator; the v1.1.0 keyboard and fullscreen results are in 8.1. “Passed” does not guarantee the same behavior on vivo or any other OEM ROM, or with every third-party app.

---

## 9. Build from source

The project is pure Java with native Android framework APIs. It does **not** depend on Gradle or AndroidX. The build script runs aapt2 → aidl → javac → d8 → zipalign → apksigner directly.

Requirements:

- JDK 17+ (developed with Java 21; javac uses `-source/-target 17`).
- Android SDK: Platform `android-35` or newer and Build-Tools `35.0.0` or newer. The script automatically picks the first available of platforms `android-37.0 / android-37 / android-36 / android-35` and build-tools `37.0.0 / 36.1.0 / 36.0.0 / 35.0.0`.
- The four Shizuku runtime jars are already included in [`libs/`](libs) (Apache-2.0): `shizuku-api.jar`, `shizuku-provider.jar`, `shizuku-shared.jar`, `shizuku-aidl.jar`.

PowerShell on Windows:

```powershell
# Prefer a pure ASCII path (for example E:\ShadeDeck) or use a directory junction;
# aapt2 may fail to open directories passed through a non-ASCII path.
$env:ANDROID_SDK_ROOT = 'C:\Android\Sdk'
powershell -NoProfile -ExecutionPolicy Bypass -File E:\ShadeDeck\tools\build.ps1
# Output: dist\ShadeDeck-v1.1.0.apk
```

Notes:

- `tools/build.ps1` reads `ANDROID_SDK_ROOT`; if unset it tries `C:\Android\Sdk` and `E:\AndroidSdk`. It selects an available Platform from `android-37.0 / android-37 / android-36 / android-35` and Build-Tools from `37.0.0 / 36.1.0 / 36.0.0 / 35.0.0`. The v1.1.0 APK was actually compiled with Platform 35 + Build-Tools 35.0.0 while still targeting SDK 36.
- On first build, `keytool` generates a local self-signed keystore at `keys/shadedeck.keystore`. The demo password is in the build script and is only for local self-signing; replace it and use your own release key for any store distribution. The `keys/` directory is ignored by Git and is not included in this repository or in the source archive.
- The build script was written for Windows. Other systems can reproduce the same aapt2/aidl/javac/d8/apksigner steps manually.

### Repository layout

```text
shadedeck/
├─ app/
│  ├─ AndroidManifest.xml
│  ├─ aidl/com/shadedeck/app/IDeckService.aidl
│  ├─ aidl/android/view/Surface.aidl
│  ├─ java/com/shadedeck/app/
│  │  ├─ MainActivity.java          home, Shizuku permission, layout and app ordering
│  │  ├─ AppPickerActivity.java     app picker and search
│  │  ├─ DeckActivity.java          deck UI, cards, touch, focus chips, organize mode
│  │  ├─ DeckController.java        Shizuku sessions, virtual-display lifecycle, Surface, input
│  │  ├─ DeckService.java           foreground service and persistent notification
│  │  ├─ DeckTileService.java       Quick Settings tile
│  │  ├─ DeckStore.java / DeckEntry.java  local configuration
│  │  ├─ DeckBackgroundView.java / Ui.java  custom backdrop and design helpers
│  │  ├─ FloatingHandleView.java    translucent fullscreen handle (tap exit, hold/drag move)
│  │  └─ server/DeckGuestService.java  privileged shell-uid-2000 service
│  └─ res/                          icons, theme, colors, strings
├─ libs/                            Shizuku API jars (Apache-2.0)
├─ tools/build.ps1                  Windows build script
├─ tools/make_overview.py           screenshot montage generator
├─ docs/screenshots/                real test screenshots and overview
├─ dist/                            APK, source archive, 7z bundle
└─ README.md / README_EN.md         Chinese / English documentation
```

### Third-party components and references

- Runtime dependency: [Shizuku](https://github.com/RikkaApps/Shizuku) (Apache-2.0). The four helper jars in `libs/` come from the official Shizuku release. There are no other third-party libraries or ad SDKs.
- Virtual-display flags such as `TRUSTED`, `OWN_DISPLAY_GROUP` and `OWN_FOCUS`, plus `InputManagerGlobal.injectInputEvent` and `IWindowManager.setDisplayImePolicy`, are hidden/framework privileged APIs invoked from a process running under Shizuku’s shell identity. They are not stable public APIs and may change between Android releases.
- The implementation was informed by public community discussions and open projects about Shizuku virtual displays (including the public READMEs of VirtualCast and MacDesk); no unlicensed source code was copied. This is an independent MVP provided as-is, without warranty. Evaluate device compatibility and data risks before relying on it.

---

## 10. Possible next steps

In priority order relative to the original goal:

1. **Native shade integration:** requires root, a modified ROM/SystemUI or LSPosed; or continue with the Quick Settings tile + independent deck. The latter is what this release implements without root.
2. **Text input follow-up:** the v1.1.0 keyboard focus fix is verified on the Android 15 test emulator; confirm it on vivo/OriginOS and other OEM IMEs. Non-keyboard text injection, clipboard and physical-keyboard passthrough remain open.
3. **Multi-touch and hardware keyboard:** extend AIDL to accept multi-pointer `MotionEvent` arrays and forward host key events.
4. **Physical-device tuning:** test on the target vivo/OriginOS model, verify background survival, virtual-display flags and Shizuku startup flow, and add ROM-specific battery/auto-start guidance.
5. **Custom layout editor:** freeform drag/drop and per-card sizing instead of the current three global presets.

---

## 11. Short conclusion

ShadeDeck v1.1.0 is **not** an app that embeds interactive cards inside the stock notification shade. Under the no-root constraint it is a working, interactive, deliverable app based on real Shizuku virtual displays: a **Quick Settings tile → independent control deck** with live app cards, tap/swipe/back injection, 4-grid / 6-grid / fill / fullscreen layouts, in-card soft-keyboard typing, background persistence and safe cleanup.

If that entry flow fits your needs, install the APK and try it. If the requirement is strictly native in-shade embedding on vivo, that requires giving up the no-root constraint.
