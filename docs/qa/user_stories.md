# JW Player - User Stories

Backlog covering the app's implemented functionality, numbered PLAYER-001+
and grouped by epic for readability only. Jira is the source of truth for
full ticket detail; this file exists so the AI code reviewer (ai-review.yml)
has a standing record of user-observable behavior to check new changes
against. The reviewer appends one entry per merged PR whose story isn't
already represented here - human edits are still welcome, just don't expect
the numbering or formatting to wait for you. Each story's `Jira Issue ID`
links to its real Jira ticket.

## Epic: Library Browsing & Navigation

### PLAYER-001: Choose root library folder
**Jira Issue ID:** JWP-4
As a user, I want to select a root folder for my music library so the app knows where to browse from.

**Acceptance Criteria:**
- Settings screen has a "Root Folder" section with a button that opens the system folder picker.
- Selecting a folder persists it (survives app restart) and grants persistable read permission.
- The button label shows the currently selected folder's name, or "Select Folder" if none chosen.
- If no root folder is set, the main screen shows "set the root folder" instead of a file list.

### PLAYER-002: Browse folder contents
**Jira Issue ID:** JWP-5
As a user, I want to see the folders and playable audio files inside my current folder so I can find what to play.

**Acceptance Criteria:**
- Lists subfolders (alphabetical, case-insensitive) followed by playable audio files (mp3, m4a, wav; alphabetical).
- Hidden entries (names starting with ".") are excluded.
- Folders show a folder icon; files show a music-note icon.

### PLAYER-003: Navigate into a subfolder
**Jira Issue ID:** JWP-6
As a user, I want to tap a folder to open it and see its contents.

**Acceptance Criteria:**
- Tapping a folder row navigates into that folder and displays its contents.

### PLAYER-004: Hardware back button navigates up one folder level
**Jira Issue ID:** JWP-7
As a user, I want the system back button to take me up to the parent folder when I'm browsing a subfolder.

**Acceptance Criteria:**
- When the current folder is not the root folder, pressing the system back button navigates to the parent folder.

### PLAYER-005: Hardware back button backgrounds the app at the root folder
**Jira Issue ID:** JWP-8
As a user, I want the system back button to background the app once I'm back at my root folder, matching normal Android behavior.

**Acceptance Criteria:**
- When the current folder is the root folder, pressing the system back button backgrounds the app instead of navigating anywhere further.

### PLAYER-006: Pinned subfolder name header
**Jira Issue ID:** JWP-9
As a user, I want to always see which subfolder I'm in, even while scrolling its contents.

**Acceptance Criteria:**
- When browsing any folder other than root, the folder's name is shown as a fixed header at the top of the screen.
- The header does not scroll away as the folder's contents are scrolled.
- Tapping the header navigates up to the parent folder.

### PLAYER-007: Scroll position indicator arrows
**Jira Issue ID:** JWP-10
As a user, I want a visual cue when a folder's contents overflow the screen, so I know there's more to see.

**Acceptance Criteria:**
- When there are items below the visible area, a static down arrow replaces the bottom visible row.
- Scrolling to the true bottom removes the down arrow and shows the real last item.
- Once scrolled away from the top, a static up arrow replaces the top visible row.
- Scrolling back to the top removes the up arrow.

### PLAYER-008: Highlight currently playing file
**Jira Issue ID:** JWP-11
As a user, I want to see which file is currently playing while browsing its folder.

**Acceptance Criteria:**
- The file matching the currently playing track is visually highlighted (inverted colors) in the list.

### PLAYER-009: Cache visited folder listings for the browsing session
**Jira Issue ID:** JWP-12
As a user, I want folder navigation to feel fast when I revisit a folder I've already browsed.

**Acceptance Criteria:**
- Each folder's listing is read from disk once per browsing session and cached by folder location.
- Revisiting a cached folder (e.g. via the back button) does not re-read from disk.
- The cache is scoped to the main library screen; leaving to Settings and returning clears it.

### PLAYER-010: Prefetch subfolder contents one level ahead
**Jira Issue ID:** JWP-13
As a user, I want drilling into a subfolder to feel instant most of the time.

**Acceptance Criteria:**
- While viewing a folder, the contents of each of its immediate subfolders are read in the background without blocking the UI.
- If the user navigates again before a prefetch finishes, the in-flight prefetch for the old folder is cancelled.

### PLAYER-026: Empty-library placeholder text
**Jira Issue ID:** JWP-42
As a user who hasn't picked a root folder yet, I want the main screen to tell me what to do next.

**Acceptance Criteria:**
- When no root folder has been selected (or no current folder is resolved), the main screen shows the placeholder text "Please choose a root folder " instead of a file list.

## Epic: Library Playback

### PLAYER-011: Play a file from the library
**Jira Issue ID:** JWP-14
As a user, I want to tap a song to start playing it and queue up the rest of the songs in that folder.

**Acceptance Criteria:**
- Tapping a file begins playback and builds a queue from all playable files in that same folder (siblings), in the order shown.

### PLAYER-012: Play/pause toggle
**Jira Issue ID:** JWP-15
As a user, I want a single button to play or pause the current track.

**Acceptance Criteria:**
- Mini player shows a play/pause icon button reflecting current state and toggles playback on tap.

### PLAYER-013: Display current track title and artist
**Jira Issue ID:** JWP-16
As a user, I want to see what's currently playing.

**Acceptance Criteria:**
- Mini player shows "Artist - Title" (or just the title if there's no artist metadata) on a single line.
- Text that overflows the available width scrolls automatically (marquee).

### PLAYER-014: Display elapsed time
**Jira Issue ID:** JWP-17
As a user, I want to see how far into the track I am.

**Acceptance Criteria:**
- Elapsed time is shown as MM:SS, centered above the seek bar, and updates continuously during playback.

### PLAYER-015: Tap-to-seek on the seek bar
**Jira Issue ID:** JWP-18
As a user, I want to tap anywhere on the seek bar to jump playback to that position.

**Acceptance Criteria:**
- Tapping a point on the seek bar seeks the track to the proportional position.

### PLAYER-016: Drag-to-seek on the seek bar
**Jira Issue ID:** JWP-19
As a user, I want to drag the seek bar's thumb to scrub through the track.

**Acceptance Criteria:**
- Dragging along the seek bar previews the seek position live and commits the seek on release.

### PLAYER-017: Skip buttons (restart / previous track, next track)
**Jira Issue ID:** JWP-20
As a user, I want dedicated buttons to jump between tracks.

**Acceptance Criteria:**
- The "previous" button restarts the current track from 0:00 if more than 3 seconds have elapsed; otherwise it jumps to the previous track in the queue.
- The "next" button advances to the next track in the queue; it does nothing when already on the last track (no wrap).

### PLAYER-018: Seek buttons (press-and-hold fast-forward / rewind)
**Jira Issue ID:** JWP-21
As a user, I want press-and-hold buttons to quickly scrub forward or backward through a track.

**Acceptance Criteria:**
- Holding the rewind/fast-forward button seeks continuously (accelerated) in that direction while held, muting audio during the hold.
- Reaching the start while rewinding seeks to 0:00, restores volume, and resumes playback.
- Reaching the end while fast-forwarding advances to the next track (no wrap if already on the last) and restores volume.
- Releasing before hitting either boundary restores volume and resumes playback at the current position.

### PLAYER-019: Auto-advance to next track
**Jira Issue ID:** JWP-22
As a user, I want the next track to start automatically when the current one finishes.

**Acceptance Criteria:**
- When a track finishes playing naturally (not via a skip action), the next track in the queue plays automatically.
- If the last track in the queue finishes, playback stops.

### PLAYER-026: Bluetooth headset playback control
**Jira Issue ID:** JWP-38
As a user, I want to play, pause, and skip tracks using my Bluetooth headset's controls.

**Acceptance Criteria:**
- Play/pause, next, and previous commands issued from a connected Bluetooth device control playback the same as the on-screen buttons.
- Library playback is backed by a real player queue (not one track loaded at a time), so native next/previous transport commands work correctly at any point in the queue.

### PLAYER-027: Show track title and artist in playback notification
**Jira Issue ID:** JWP-39
As a user, I want the current track's title and artist to show up in the system media notification and on my Bluetooth headset/car display, so that I know what's playing without opening the app.

**Acceptance Criteria:**
- Pulling down the notification shade while a library track is playing shows the track's actual title and artist in the system media notification, not blank.
- Skipping to another track (on-screen next/previous, or via a connected Bluetooth headset) updates the notification to the new track's title and artist.
- A paired Bluetooth headset or car head unit with a display shows the same title/artist.

### PLAYER-028: Prompt for notification permission and clean up the playback notification lifecycle
**Jira Issue ID:** JWP-40
As a user on Android 13+, I want to be prompted to allow notifications so the playback notification appears with working controls, and I want it to disappear when nothing is playing, so that my notification shade doesn't show a stale player.

**Acceptance Criteria:**
- The first time playback (library or white noise) starts on Android 13+, the app requests the POST_NOTIFICATIONS runtime permission once; it is not requested at app launch, and is not requested again once granted.
- If the permission is denied, playback and Bluetooth/media-session controls keep working normally; only the system notification is absent, with no crash and no extra app-triggered re-prompting beyond what Android itself allows.
- If granted, the media-style notification (built entirely from Media3's defaults) is shown whenever a track is playing, its play/pause action matches the current state, and its play/pause/next/previous controls work.
- Tapping the notification opens MainActivity.
- Toggling white noise off, or a library track reaching the end of the queue, stops the player and clears playback mode, which removes the notification and ends the foreground service state.

### PLAYER-029: Seek bar tap uses the currently playing track's duration
**Jira Issue ID:** JWP-41
As a user, I want tapping the seek bar to jump to the position I tapped, regardless of which track played first, so the seek position always matches where I tapped.

**Acceptance Criteria:**
- Tapping (or drag-releasing) the seek bar computes the seek target from the currently playing track's duration, not the duration of the first track played this session.
- This holds after switching between tracks of different lengths within the same app session, without needing to restart the app.

### PLAYER-030: Show total track time next to elapsed time
**Jira Issue ID:** JWP-44
As a user, I want to see the total length of the track next to the elapsed time, not just how far I've gotten.

**Acceptance Criteria:**
- When the track's duration is known, the elapsed time text shows "\<elapsed\> / \<total\>" (e.g. "1:02 / 3:45").
- Both the elapsed and total time switch from MM:SS to H:MM:SS once the time reaches an hour.
- If the duration isn't yet known, only the elapsed time is shown (no "/ total" suffix).
- The accessibility label for the elapsed time text reflects the same "\<elapsed\> / \<total\>" (or elapsed-only) value.

## Epic: White Noise

### PLAYER-020: Select white noise file
**Jira Issue ID:** JWP-23
As a user, I want to choose an audio file to use as white noise.

**Acceptance Criteria:**
- Settings screen has a "White Noise" section with a button that opens the system file picker (single audio file).
- The selection persists across app restarts.

### PLAYER-021: Play/pause white noise
**Jira Issue ID:** JWP-24
As a user, I want to start or stop white noise playback from Settings.

**Acceptance Criteria:**
- A play/pause button toggles white noise playback.
- White noise loops continuously while playing.

### PLAYER-022: White noise and library playback are mutually exclusive
**Jira Issue ID:** JWP-25
As a user, I don't want white noise and my music to play at the same time.

**Acceptance Criteria:**
- Starting white noise playback replaces whatever library track was loaded; the two never play simultaneously.
- Starting library playback (tapping a file, or pressing play in the mini player) replaces white noise if it was playing.
- Pressing play in the mini player while white noise is active resumes the last library track instead of resuming white noise.

## Epic: App Shell & Layout

### PLAYER-023: Splash screen
**Jira Issue ID:** JWP-26
As a user, I want a quick branded splash on launch rather than jumping straight into the app.

**Acceptance Criteria:**
- On launch, shows "jw player" as a single line of bold, rainbow-gradient text on a black background for 1.5 seconds.
- After 1.5 seconds, proceeds automatically to the main screen (or the "set root folder" prompt if none is set).

### PLAYER-024: Dark theme
**Jira Issue ID:** JWP-27
As a user, I want the app to use a dark theme throughout.

**Acceptance Criteria:**
- All screens (library browser, mini player, settings) use a dark color scheme.
- System status bar and navigation bar are styled dark to match.

### PLAYER-025: Accessible content descriptions for screen readers
**Jira Issue ID:** JWP-28
As a low-vision user relying on a screen reader (e.g. TalkBack), I want every interactive element to announce a clear, meaningful label so I can navigate and use the app.

**Acceptance Criteria:**
- Every tappable folder row announces "folder \<name\>"; every tappable file row announces "file \<name\>"; the pinned subfolder header (which navigates up to the parent) announces "folder \<name\>" as well.
- The scroll-edge up/down arrow indicators announce "More folders or files above" / "More folders or files below" instead of being silent/decorative.
- The mini player's title/artist line announces "Now playing: \<title\>"; the elapsed time announces "Elapsed time \<MM:SS\>"; the seek bar announces "Seek bar".
- The play/pause button (mini player and the white-noise toggle in Settings) announces "Play"/"Pause" (or "Play white noise"/"Pause white noise"), reflecting current state, instead of a static "Play or pause".
- The press-and-hold seek (fast-forward/rewind) buttons are exposed to accessibility services as buttons with a description ("Seek backward"/"Seek forward"), not just an unlabeled tappable icon.
- Settings screen's root-folder and white-noise-file buttons announce "folder \<name\>" / "file \<name\>" when a selection exists, or a descriptive prompt ("Select root folder" / "Select white noise file") when none is set.
- None of the above changes what is visually displayed on screen - only the label exposed to accessibility services.

**Known limitation:** the press-and-hold seek buttons are built on a raw gesture detector (not a standard clickable control), so while they are now correctly labeled and reachable by a screen reader, a screen reader's simulated "double-tap to activate" may not trigger the same hold-to-seek gesture as a real press-and-hold. Flagged here rather than silently claimed as fully solved.

## Epic: Favorites

### PLAYER-031: Favorite folders
**Jira Issue ID:** JWP-46
As a user, I want to long-press a folder to save it as a favorite and browse my favorites from a star icon, so I can jump back to folders I listen to often without re-navigating the tree.

**Acceptance Criteria:**
- Long-pressing a folder row in the library browser adds it to the favorites list and shows an "Added to favorites" toast, using the same toast mechanism as "added to queue". Long-pressing a folder already in the list does not show the toast again.
- A star-outline icon next to the settings gear (top-right) opens the favorites list.
- The favorites list shows each entry as "\<folder name\> (\<parent folder name\>)", clipped with no wrapping if it overflows the screen width, sorted alphabetically by folder name.
- If no favorites are saved, the favorites list shows "Tap and hold a folder to add to favorites" instead of an empty list.
- Tapping a favorite navigates to that folder and starts playing its first file (by listing order), replacing the current queue; if the folder has no playable files, it just navigates there without starting or stopping playback.
- Long-pressing a favorite removes it from the list.

### PLAYER-032: Favorites icon and list polish
**Jira Issue ID:** JWP-47
As a user, I want the favorites star icon to look more polished and each favorites list entry to show a folder icon, so the favorites UI is easier to scan and visually consistent with the rest of the app.

**Acceptance Criteria:**
- The icon that opens the favorites list is a filled, rounded-point star (instead of an outlined star), positioned closer to the settings gear icon.
- Every entry in the favorites list shows a folder icon to the left of its "\<folder name\> (\<parent folder name\>)" label.

### PLAYER-033: App version on splash and settings screens
**Jira Issue ID:** JWP-48
As a user, I want to see the app's version number so I can tell which build I'm running.

**Acceptance Criteria:**
- The splash screen shows the app version ("v0.9") below the "jw player" title, in the same rainbow-gradient bold style but at 2/3 the font size.
- The Settings screen shows the app version ("v0.9"), centered, at the bottom of the screen.

## Epic: Queue

### PLAYER-034: Queue icon and queue screen
**Jira Issue ID:** JWP-49
As a user, I want a dedicated queue screen so I can see which songs I've queued up with a long press and remove ones I no longer want to hear.

**Acceptance Criteria:**
- A document-style icon, to the left of the favorites icon on the main screen, opens the queue screen.
- If the queue is empty, the queue screen shows "Tap and hold a song to add it to the queue" instead of an empty list.
- If the queue has songs, each is shown with a music note icon to the left of a "\<song title\> (\<containing folder name\>)" label.
- Long-pressing a queued song removes it from both the queue screen's list and the live playback timeline.

### PLAYER-035: Jump to a track's folder from the mini player or queue
**Jira Issue ID:** JWP-50
As a user, I want to tap a track's title to jump to the folder it lives in with that track highlighted, so I can quickly find it in the library without manually navigating there.

**Acceptance Criteria:**
- Tapping the mini player's title/artist text navigates the main screen to the folder containing the currently playing (or last played) track and highlights that track's row.
- Tapping a song on the Queue screen navigates to the folder containing that song, highlights its row, and returns to the main screen.
- The highlighted row reverts to following the currently playing track once the user navigates to a different folder or starts playing a different track.
