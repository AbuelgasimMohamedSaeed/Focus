# Changelog

## 2026-12-05.31 · web · app · laptop
- Extra time after a goal is checked too: "Still focusing?" 30 minutes after the goal ends, then every 30 minutes, 5 minutes to press Yes. No answer: only the goal (plus the extra time you confirmed) is saved. A forgotten 45-minute goal saves 45 minutes, not 19 hours.
- Linked devices: a sit that ended on one device can never come back to life on another (it did when the phone opened after the laptop had ended it and run another sit). A stopped sit is saved once, never twice.
- Android: the app watches your linked devices' sit in the background (about every 15 minutes), so a sit started on the laptop gets "Time's up" and "Still focusing?" with Yes on the phone. Yes on any phone is shared, so no device stops the sit; with two phones neither shows a false "stopped".
- Laptop: "Still focusing?" as a Windows notification when Focus is closed or behind other windows; no answer in 5 minutes and Focus opens unseen to stop the sit, then closes again (on waking if the laptop slept). A count-up no longer gets a wrong "time's up" at 3 hours. The laptop app now updates itself from GitHub each time it opens.

## 2026-12-05.30 · web
- Classic is the only look for now. The Forest look, the garden, Mars, the 3D island, challenges and coins are closed while the Forest look is rebuilt (it lives on the `forest` branch until it's published). Nothing is deleted: sits made with the Forest look show as normal sits.
- The Timeline shows every sit as a sit ("You sat 25 min", "You ended a sit early"); Zikr says "Daily Zikr done".
- Rooms speak Classic: "Sit solo / Sit together", "the sit ended for everyone", and your own face is your letter like your friends'.
- Lighter: the app file is 18% smaller, and phones no longer download 5.5 MB of Mars files for offline use.
- Arabic for all of it, plus "You sat …" in the Timeline.

## 2026-12-05.29 · web · app
- Count-up check-in: every 30 minutes a "Still focusing?" card with a Yes button (vibration and a soft bell; shows over a dimmed screen). No Yes within 5 minutes ends the sit at the last Yes, so a forgotten timer can't save time you didn't sit. At 3 hours a last check: Yes saves all 3 hours. Paused time is never asked about.
- Android: with Focus closed or the phone locked, the check comes as a notification with a Yes button (answer it without opening Focus); opening it brings up the card. If nobody answers, a "Your sit stopped" notification follows.
- Arabic for all of it.

## 2026-12-05.28 (check-up)
- Fixed: Mars ambient sounds crashed on start (a comment had swallowed a line of code).
- Data safety: a finished sit is saved before anything is drawn; unreadable saved data is kept as a copy instead of being overwritten; a full phone now says it can't save instead of silently losing sits; a second tab of Focus can no longer save over sits kept in another tab.
- Battery: linked devices and rooms close their live connections 20 s after Focus goes to the background (they reopen and catch up when you return); the update check reads 8 KB instead of the whole app, and not while hidden; the sounds indicator and the 2-minute sync rest while hidden.
- Speed: opening Focus on a slow connection waits at most 1.5 s before using the saved copy; Mars redraws its shadows every 2nd–4th frame (same picture, less work); the sound engine is made on your first touch instead of on the Start press.
- Offline: missing files no longer get the app page in their place; a bad moment on the website opens the saved app; the photo cache keeps the latest 60 photos.
- Android: if the page's engine crashes or runs out of memory, Focus reopens instead of closing.
- Laptop: links to other sites open in the browser, never inside Focus; a crashed page reloads itself (takes effect with the next laptop install).
- Arabic: "until" on the Start button, and four screen-reader labels; the backup note says "this device" instead of "this laptop".

## 2026-12-05.27
- Battery: after 2 calm minutes in a sit the screen dims softly; in the Android app the real screen brightness goes down too. The first touch only brightens it again (it can't pause the sit). Time's up, the end of a sit, or leaving Focus bring the normal brightness back. Settings › Focus tools › Dim the screen in a quiet sit (on by default).

## 2026-12-05.26
- Battery: the 3D tree draws smoothly only while something moves, then settles into a still picture (home screen: from full processor use to about 1%). In a sit it redraws only when the tree has visibly grown.
- Battery: nothing animates forever on screen; in a quiet sit the glow and the sound waves rest. The Sit page ring no longer re-animates 4 times a second behind the sit screen.
- Battery: each sound checks its volume 2.5 times a second instead of 25, fast only while fading or blending.
- Battery: Mars stops all its work once closed (it kept drawing 60 times a second in the background).
- Fewer wake-ups: small checks now ride on the clock's beat.

## 2026-12-05.25
- The timer stands at 10 minutes every time Focus opens.
- Sounds list in a sit: tap any sound to switch to it. "↓ MB" downloads a sound right there; "On phone" shows it is saved; ✓ marks only the sound playing. Fixed: every tap landed on the last sound's mark and asked to remove it.

## 2026-12-05.24
- Count up from zero stops by itself at 180 minutes and is saved as a completed sit.
- Touch screens (phones, tablets, touch laptops): Start, the time and the pause button take the finger themselves, so a Windows press-and-hold can't swallow a tap or a hold.
- If something ever breaks, a small note shows the reason instead of a silent freeze.
- Sounds start the moment you choose them: a 30-second opening clip kept on the phone plays at once; the full recording takes over at 20 s, blended. With no internet the clip carries on instead of silence. The speaker turns while a sound loads and says why if it can't play.
- The sounds list in a sit has a download mark beside each sound.
- The start of a sit is one smooth movement: no empty flash, no dark shading, no blinking time, nothing fading in again at the end. The time no longer breathes during the first 10 seconds; Cancel stays clear.
- Tick-tock lands exactly on each second; the digits change on the second.
- Rooms update live, Create room opens at once, a late copy of the room can't cancel a sit that just started.
- The mouse wheel works on the time card, every notch counts.
- Settings: Intention before Start, Three breaths, Reflection after each sit and Soft buzz removed; one rest day a week is always on.
- Fixed: Arabic mode broke on some text.

## 2026-12-05.23
- Rooms are live: plant together across phones. Create a room (your name, a code to share) or join with a code. The host sets the time and starts; every phone starts and ends at the same moment, by the database's clock. Friends see "Waiting for the host". If one gives up, every tree withers ("Sara gave up, every tree withered"); cancelling in the first 10 seconds stops it for everyone with nothing withered. The host's Exit room closes it for all.
- Talking in a room: tap a face. Reactions (with a love set, hearts float up), hold one for many more, a short message, or (a friend) a time to suggest that the host can Use with one tap. During a sit, reactions only. Nothing is kept: bubbles over the faces fade in seconds.
- Fixed: Arabic mode broke on some text (one pattern in the translation list was damaged).
- Database rules: rooms/CODE added (read and write only with the code).

## 2026-12-05.22
- Stopwatch: "Start from zero, with no limit". The stopwatch is always solo, so the solo/together button hides on the clock.
- Together needs a set time, 10 minutes at the least: the lines under 10 dim and the ruler glides back to 10.
- Inside a room: you and a + above the tree (the + opens the invite card, its refresh looks again for friends who joined), and Exit room under Start with a glass card (Exit in red, Cancel). Joining with a code takes you straight into the room.

## 2026-12-05.21
- Home shows only the time. Tap it and a glass card rises: Timer or Stopwatch, the big number of minutes, the lines (all the same length) to swipe from the stopwatch (count up, no goal) to 180, and Start focus. A glowing fingertip shows how to swipe the first times; "Tap the time to change it" shows on the home screen at first. New users start at 5 minutes.
- In the card: plant solo or together. Together: Create room (a room code to share, a new code button) or Join room (type a friend's code), or Cancel. Live rooms with friends come later; the code is kept.
- The start animation measures the screen: the time and the tree grow in the middle and never pass the edges, nothing moves to the sides.
- The ruler was measured wrong when Focus opened on another page (it stopped at 90 and the time didn't match the line): fixed, the time now follows the line every frame. No more bounce on every step.

## 2026-12-05.20
- New timer: the time always reads in minutes (20:00, 180:00). The ruler shows only when you tap the time and tucks away after a moment. Its first spot is the clock: count up from 00:00 with no goal, until you end it (ending saves it; in the Forest look the tree grows over the first hour). Then one line every 5 minutes up to 180. The running clock reads in minutes too (125:03). The old Count down / Count up setting is now that clock spot.
- Starting a sit: the timer comes from far away, small, grows past its size toward you and settles back. The page behind leans in and blurs away. Both looks. The menu still works during a sit.
- Focus sounds play through the phone's own media player now (not mixed in code), which removes the stutter.
- Plain words across the app: no more "phrase · phrase" lines or two short sentences in a row (Arabic updated). The done screen shows minutes (125 min).

## 2026-12-05.19
- The sit is the deep focus: Start zooms smoothly onto the time (about 2 seconds). No separate Deep focus view or button. Both looks.
- During a sit the menu stays at the top left (Dhikr, Progress, Settings ... while the sit keeps running; its bar takes you back to the timer). The bell button sits beside the menu.
- The timer shows only the sit's label (for example Study) above the time; today's total stays on Progress.
- The give-up screen shows the sit's label.
- The phone's back button no longer leaves the timer; the app goes to the background and the sit keeps running.
- The 5-minute line on the ruler runs down to the alarm clock.
- Plainer words on the sit screens: "Get settled, cancelling is free", "Planting your seed", "Nothing was saved", "Every minute you sat still counts".

## 2026-12-05.18
- The square stop button is gone: the pause button does both (tap to pause, hold to end, which asks first).
- The clock under 5 minutes on the time ruler is a little bigger, in the classic alarm-clock shape (two bells on top, little feet).
- Deep focus: no "Leave deep focus" and no "Hide photo" at the bottom. The phone's back gesture leaves Deep focus; the photo always stays.

## 2026-12-05.17
- 5 is 5: the clock starts at the full time the moment you press Start (no extra 10 seconds). The first 10 seconds (5:00 to 4:50) are free: only a "Cancel (9)" button shows, and cancelling saves nothing. Both looks.
- After that: a stop button beside pause. Stop (or holding pause) asks "Give up this session?" with No / Give up. Forest: "There will be a withered tree in your garden." Classic: "Your sit ends now. The minutes so far still count."
- After giving up: "It's okay. Try again next time." (Classic: "Ended early · every minute counts"), a card with how long you focused (for example 20s), and Continue.

## 2026-12-05.16
- Inside a sit, the sound's name shows beside the speaker: "Playing: Soft Rain · Long press to change sounds". Tap the speaker: the sound and the name go; tap again: they come back.
- Hold the speaker: a small list of the sounds over the sit, each name with a tiny round photo the size of the letters and a check on the one playing. The sound rests while the list is open; choosing one closes the list and plays it; tapping outside brings the sound back.
- In the Forest look the coins hide while the name shows.

## 2026-12-05.15
- Sounds belong to the sit: the chosen sound starts when a sit starts and stops when it ends (soft 6 s fade, if on) or is cancelled. Opening Focus never plays a sound by itself. On the Sounds page outside a sit, tapping a card is a preview that stops when you leave the page; tap the chosen card again (or "No sound") for silent sits.
- The speaker button shows only inside a sit, at the top right: tap to silence the sound or play it again, hold to open Sounds. Its waves move while it plays and show a cross when silenced. In the Forest look the coins move left of it.
- The bells/clock mute button in Deep focus is now a bell, so it is never mixed up with the speaker.
- Start shows when the sit would end ("Start · ends 2:56 AM"), not when counting up.
- The time ruler has a small clock under 5 minutes, where time begins.
- Classic look touches: soft glass circle on the menu, the dots fade toward the edges, a faint light behind the time, a soft glow on the numbers and the needle, a pearl Start button.

## 2026-12-05.14
- Download a sound to play it offline: each card has a small pill with its size; tap to download (a ring shows the progress, tap again to cancel), then it shows "Offline". Tap "Offline" to remove it (asks first). Downloaded sounds play the full recording with no internet; Focus asks the phone to keep them.
- With no internet and a sound not downloaded, a short note says so.

## 2026-12-05.13
- Sounds page redesigned: 8 cards with real photos (Soft Rain, Thunderstorm, Rain on Glass, Fireside, Ocean Shore, Forest Stream, Summer Night, Corner Café). One sound at a time: tap to play, tap again to stop. Loudness is the phone's volume buttons.
- Removed: Scenes, saved mixes, volume sliders and playing several sounds together.
- Focus sounds and the Mars wind/inside now play the full recordings (10 to 92 minutes), then blend smoothly into their beginning, for as long as the sit runs; next time they carry on where they stopped. They stream, so they need internet.

## 2026-12-05.12
- New sounds everywhere, all real recordings Gasim chose, cleaned and levelled:
  - The sit: new start bell, new end bell (rings twice, the second softer), new tick-tock clock. Android uses the same bells.
  - Focus sounds: rain, storm, rain on a window, fire, ocean, stream, night, café are now real recordings, each a seamless 5-minute loop.
  - Buttons: new open, close, tap, switch, success, coins and water sounds.
  - Mars: wind outside, a quiet hum inside the glass houses, his breathing in the helmet, door hiss, watering, picking fruit, the robot, and footsteps (dust and floor, walk and run).
- Removed all the old sounds (the old button files, the made-by-code bells, clock, focus sounds and Mars wind).



















## 2026-12-05 · web (11)
- Dhikr: holding again now also takes back quick marks made before the last update (they start and end at the same instant, which a real count never does).

## 2026-12-05 · web (10)
- Dhikr: hold an item again to take back a quick "done outside" mark (toast "Unmarked"). Only quick marks can be taken back; a dhikr counted in the app is never touched. The removal syncs to your other devices.
- Mars: Gasim's feet stand on the floor he is on (glass house floor, house floor, dust) and on top of the stepping stones, which now lie flush with the ground instead of standing up like slabs.

## 2026-12-05 · web (9) + Android app
- Mars glass houses: each week is a square bed. Its trees stand in rows, each with clear soil around it (leaves never touch), and the square grows with more trees. The glass houses grow to hold them and stand round the base on flat ground.
- Tap a week's bed (from beside it or anywhere) to choose that week, not only the Week buttons. Empty weeks open too ("no trees here yet"). The chosen bed gets a soft light along its edge.
- Signs over the trees, like a garden game: a drop when the glass house is thirsty, a fruit when a tree is ripe. One tap waters or picks, no walking needed. The robot also picks ripe fruit when charged.
- Steps: the old made-up step sound is gone. A step now happens exactly when each foot lands (sound + footprint). Add your own step sounds in assets/sfx/steps (see README there); until then steps are silent.
- Mars fills the whole phone screen in the Android app (no bars, drawn under the camera hole; buttons stay clear of it). Needs the new app version.
- Week view: straight, the whole bed fits below the Week bar, only that week's signs show; tree card opens below the bar.
- Waking screen: glass houses are close; no joystick while Gasim sleeps.
- Sit page trees: pine has small cones under its branches (no more "eggs"); fruit hangs on short stalks all round the crown, not in a row on top.

## 2026-12-05 · web (8)
- Mars: the camera locks in behind Gasim and faces the way he walks, whichever way you send him. He walks straight, never spins. Drag to look around yourself, and it returns behind him once you let go.
- Mars glass houses: every tree stands alone in a line down its bed, with clear soil between the leaves of one tree and the next (they never touch). Beds grow as long as needed.
- Week view: the camera is tilted, so you see each tree's trunk and the space around it, and the glass house's metal bars hide so nothing crosses the trees.

## 2026-12-05 · web (7)
- Mars: the backpack and helmet are fixed to Gasim's body, so they move with every step when he walks or runs (no more trailing behind).
- Mars: walking back (S, down arrow, or joystick down) now walks him straight back toward you instead of turning him round in circles. The camera stays with him while he walks and swings behind him only when he walks forward.
- Garden page: every tree stands on its own square with space around it, at any number of trees; more trees make a bigger island. The island no longer slides under the Enter Mars button or the chart.
- Mars glass houses: wider, longer beds with more room between the trees.

## 2026-12-05 · web (6)
- Fixed: "Enter Mars" (was "Walk inside on Mars") did nothing on phones held upright and on laptops: the garden island was lying over the button. One tap now opens Mars straight away; phones turn sideways by themselves.
- Fixed: the back button inside Mars and the name tag stopped working in the last update.
- A double click no longer switches to full screen. Full screen and the mini window only come from their own buttons.
- Garden page: the care panel is now four calm tiles under the island (Water, Robot, Market, Bigger tank) with your coins at the top.

## 2026-12-05 · web (5)
- Mars: Gasim wears a proper white work suit now (fabric, not bare skin), with grey gloves and boots, a belt and an orange stripe on each arm.

## 2026-12-05 · web (4)
- Mars: Gasim turns to face you before he waves; the walking camera sits a little further back so you see more of the garden.

## 2026-12-05 · web (3)
- Mars never blocks any more. Phones turn sideways by themselves when Mars opens (the Focus app always; a phone browser when it allows it). If a phone stays upright, Mars still plays, with the buttons arranged to fit.
- Tablets and laptops play Mars at any size, with bigger controls on big screens.

## 2026-12-05 · web (2)
- Sit page: a new 3D tree on a round grass island (Stylized Nature MegaKit by Quaternius, CC0). It grows with the sit, blossoms at half way, gets its own fruit near the end (lemons, cherries, cones…), a golden fruit after sits of 90 minutes or more, and turns to dry wood if you give up. A small flag shows the label colour. During a sit in Deep focus it redraws about once a second to save the battery.
- Mars: tap Week 1–4 inside a glass house and the camera looks straight down on that bed, with Gasim beside it; tap any tree to see it or pick its fruit. Tap the week again, or walk, to go back.
- Mars: Gasim walks, jogs and stands with real motion (Universal Animation Library, Quaternius, CC0) and waves with an open hand.
- Mars: Earth is now NASA's Blue Marble photo, with clouds.
- Mars care: water lives in a tank you fill with coins (20 water = 10 coins), a bigger tank, a watering robot (50 coins a month; trees get thirsty, never die), and a market rover on Friday and Saturday that buys fruit for 2 coins each. A morning line says how many glass houses are thirsty and trees are ready to pick.
- Zikr decorations: each day your daily Zikr is done, 3 flowers, lamps or stones appear along the paths on Mars.
- New pages in the side menu: Timeline (every sit as a ticket, finished Zikr, challenges and new trees; jump to any day with the calendar), Challenges (daily, weekly and big goals with coins and rare trees, plus the Plant book), Sounds (rain, storm, window rain, fire, ocean, stream, crickets and owls, café; mix them, use scenes, save your own; a sound button on the Sit page and in Deep focus), Wisdoms (favourites and your own words).
- A calm wisdom card when Focus opens (at most every 3 hours) and when your daily Zikr is done.
- Focus tools in Settings: intention before Start, three breaths, reflection after each sit (focus 1–5, what got done), soft buzz every 5 minutes, calm night mode after 10 pm, one rest day a week for your streak.
- Progress: weekly goal ring, this week by label, your best hours, a weekly letter, and your year as a heatmap.
- Dhikr: hold an item to mark it done outside the app (counts as a normal finish, works for the hizb and the verses too).
- Soft button and planting sounds (Kenney Interface Sounds, CC0).

## 2026-12-05 · web · app
- Mars: the doubled solar panels near the base are gone, along with the invisible walls where the old panels stood.
- Mars: a new Earth, big and far away in the sky, lit by the sun with a soft blue edge; a cleaner sun with a white core, a thin blue halo (as on Mars) and a wide warm glow.
- Forest look: the planting animation no longer starts over when you switch to Deep focus or back; it carries on.
- Giving up in the first minute (after the free 10 seconds) now leaves a dry tree in your garden. It adds no time and no streak day.
- Android app: opens straight into the page's own colours (green for the Forest look), so no black flash; the bars at the top and bottom take the Forest green.
- Android app: the back button now leaves Deep focus (and closes Mars, the menu or the Give up question) instead of closing Focus.

## 2026-12-04 · web (4)
- Mars gets real 3D models and photo textures (all free CC0, see assets/mars/CREDITS.txt): a real person with a face, beard and hair in a white suit (Quaternius), real red-sand ground and real bark and leaves (Poly Haven), rovers, solar panels, a radar and big rocks (Quaternius).
- Glass houses are much bigger; small and medium pots now stand in the beds (no shelf).
- Solid things: he bumps into the bench, tank, panels, rovers, rocks, nameplate, watering can and signs instead of walking through them.
- New controls: a round back button, a big "Wake up", and a round glass dock with icons (Water, View, Night, Home, Leave, Sound).

## 2026-12-04 · web (3) · app
- Mars, your 3D garden: Your garden › "Walk inside on Mars". Built from your real sits: one glass house per month (last 3), 4 weeks inside, a tree for every sit (short = small pot, medium = medium pot, long = big tree in the soil, gave up = dry wood). Tap a tree for its date, time, title, label and minutes.
- GTA-style camera (left thumb walks, push far to run, right thumb looks, pinch zooms), Walk / Top view, cliffs, low sun and haze, big roomy glass houses, mini map, wind, footsteps and door sounds.
- Water is earned by sitting (1 per minute of a tree that lived) and saved; watering a glass house costs 20. No sit for 2 days and the trees get thirsty. Fruit you collect is saved with its regrow timer.
- Phones: the new app version turns Mars sideways by itself; older versions ask you to turn the phone.
- Forest look: the first 10 seconds plant a seed and water it; cancelling then is free (the sprout wilts and blows away, nothing saved). After that, stopping means giving up. No +5 / -5 once a sit starts. While a sit runs, the bubble is gone and the land sits in the middle.

## 2026-12-04 · web
- Review pass. All settings in one place: Theme, Language, Background, App Time and Backup moved from Progress into Settings (side menu).
- Arabic: the menu button and side menu are on the right, coins on the left; garden and "no streak yet" lines translated.
- Laptop: the garden is a centred column and its chart no longer stretches; Deep focus with the tree fits without overlapping the controls.
- Dhikr: the verses no longer count as a session in "Today … sessions".
## 2026-12-03 · web (17)
- Updates now also arrive during a sit: when you switch away from Focus, it loads the new version, and the sit carries on where it was.
## 2026-12-03 · web (16)
- Fix: in Deep focus with the Forest look, holding to end showed nothing, so a sit could not be ended. The "Give up?" check now appears there too.
- Deep focus: the menu button no longer sits on top of the mute button.
## 2026-12-03 · web (15)
- The bubble's sky follows the real time: fresh green by day, a warm sunset with a low sun from 5 pm, and a night sky with twinkling stars and a crescent moon from 7 pm.
- Two butterflies drift around the tree while it grows (not at night).
- When a sit is done, a light rain waters the tree before it sparkles.
- Your garden now floats in space: a starfield with Mars behind it.
## 2026-12-03 · web (14)
- Settings moved into the side menu (with Mini window and Full screen on tablet and laptop). On the Sit page only your coins sit at the top right.
## 2026-12-03 · web (13)
- Rare trees, each with its own shape: Blue spruce (350), Japanese red maple (500), Weeping willow (600), Baobab (700), Rainbow eucalyptus (800), Dragon blood tree (1000).
- Garden: a textured block (grass tufts and flowers, grass dripping over the edge, layered soil with pebbles, a shadow), a wooden "No trees yet" sign when empty, and a Focused time chart under it (by hour, day, date or month).
- Forest look: no count-up option; it always counts down so the tree grows toward the end.
## 2026-12-03 · web (12)
- Timer settings moved up to the top bar of the Sit page; Start stands alone at the bottom.
## 2026-12-03 · web (11)
- New home: the bottom tabs are gone; the pages (Sit, Dhikr, Progress, App Time, Your garden) open from the two lines at the top left.
- Sit page: no totals (they're in Progress) and no saying (it comes when a sit ends). The label and a session title sit at the top; in the Forest look your coins are at the top right and your tree is in the middle — tap it to choose another tree. The time slider and Start stay below.
- Forest look: ending early asks "Give up? Your tree will wither." first; a withered tree is bare branches.
- The session title is saved with the sit and shown when it ends.
## 2026-12-03 · web (10)
- More trees to unlock: Birch (120), Lemon tree (200), Jacaranda (300), Golden ginkgo (400).
- Garden: the grass now sits on a solid soil block; fuller trees.
- Forest look while sitting: clean and big. The quote steps aside, the bubble is larger, the tree casts a soft shadow, and a warm light glows around the seed while it's small.
## 2026-12-03 · web (9)
- Your garden: tap "Your forest" on Progress. Day, Week, Month or Year: every tree you grew, withered ones too, on a grass plot that grows with them (2×2 up to 4 trees, 3×3 up to 9, 4×4 up to 16…), with the total time.
## 2026-12-03 · web (8)
- Trees redrawn: a trunk with roots and branches and a crown of many small leaves (maple stars, oak leaves, cherry blossoms, jagged pine tiers). Withered trees keep a few dry leaves.
- Smooth growth: the trunk and crown ease to their size and each new leaf opens on its own, following the time; no jumps.
- Forest look: no background photo; no black flash when Focus opens.
- Deep focus: "Leave deep focus" moved to the bottom, quiet.
- Phone: Mini window and Full screen are hidden (tablet and laptop keep them).
- After Focus updates itself it says "Focus updated" once.
## 2026-12-03 · web (7)
- Timer settings: the bell sound and interval bell choices are gone (interval bell off). The looks are now called Classic and Forest.
## 2026-12-03 · web (6)
- Less crowded: smaller buttons everywhere (Start/Deep focus, pause, −5/+5, settings, tabs). The tree on the Sit page now takes only the room that is left, so it never covers the label or pushes the controls under Deep focus.
## 2026-12-03 · web (5)
- Tree look: a green background instead of black on the Sit page, in Deep focus and on the done screen; a bigger glowing glass bubble with a wide island, and the tree always stays inside it.
## 2026-12-03 · web (4)
- New look for the timer (Timer settings → Look): Classic ring or Tree. The tree grows on a little floating island while you sit, on the Sit page and in Deep focus; ending early withers it.
- Plants: Oak (free), Pine (60), Cherry blossom (150), Autumn maple (250). All free: 1 coin for each minute of a sit whose tree lived.
- Progress: "Your forest" shows this week's trees on a grass plot, with your coins.
- The scene: a floating island with grass, flowers and pebbles in a glass bubble; the plant sways, fireflies drift, a finished tree sparkles and a withered one drops leaves. Respects reduced motion.
## 2026-12-03 · web (3)
- Fix: a dhikr finished before 7 pm but closed after it no longer ticks the new day. Each session counts on the day its last full round was reached; old entries that ran across 7 pm go to the day they started. A session still open at 7 pm closes by itself: its rounds stay on the old day and the count carries on.
- الآيات السبع: they open by themselves when you open the Dhikr page and this morning's (from 5 am) or this evening's (from 5 pm) read is due, unless you're in the middle of another dhikr. In the list a small square fills: bottom half after the morning read, top half after the evening read; it empties at midnight. From 12 am to 5 am nothing is due.
- A linked device waits for the other's Dhikr before opening the verses, so it never takes over a count in progress.
## 2026-12-03 · web (2)
- Halfway: no more double buzz. A small dot at the bottom of the Dhikr ring lights up once you pass half.

## 2026-12-03 · web
- The hizb is now 7 short parts that fit a phone screen with no scrolling. If a part ever doesn't fit (a small screen), Next waits until you scroll to its end.
- يا لطيف: 129, once a day.
- صلاة العالي القدر renamed to الصلاة الأمية.

## 2026-12-02 · web (2)
- New: الآيات السبع — 7 verses, one at a time, twice a day: morning from 5 am, night from 5 pm. Same reading wait and hold as the hizb.
- New: صلاة العالي القدر — 7 every night, 30 on Friday night (Thursday 7 pm to Friday 7 pm). Once done, counting closes until 7 pm.

## 2026-12-02 · web
- يا حي يا قيوم is once a day: at 174 the screen stays purple on 174 of 174 and counting closes until 7 pm.
- Then the hizb (مجموع الأوراد الكبير، ص ١٠١) in 3 parts. Next opens only after time to read the part, then needs a hold; screen taps and volume buttons do nothing. Back is always there; it resumes where you left off, on both devices.
- The check for يا حي يا قيوم comes only after the hizb is read.
- The Dhikr page refreshes when you open it and at 7 pm.

## Web + Android — Dhikr rounds, live on both devices, dots menu, offline
- Dhikr rounds: the big number starts again at each goal and a small circle counts the rounds (1, 2, 3…). The screen glows in the dhikr's colour for a moment at each round.
- Only full rounds count in today's total and History (e.g. 3 × 100 · 300); a part round, like a few taps by mistake, is let go at Start fresh.
- Dhikr is live on your linked devices: the count follows within a fraction of a second, History merges, deleting a row deletes it on both.
- The live lines reconnect at once when you come back to Focus or back online, so the timer doesn't lag behind.
- History, Mini window and Full screen moved into one dots button at the top right.
- Offline: the saved copy opens at once offline or on a very slow network (3 s); the phone app falls back to its saved copy before showing the offline note.

## Web + Android — the day starts at 7 pm; Dhikr goal of the day
- From 7 pm on 30 Nov 2026, the whole app's day starts at 7 pm (right after Maghrib): today's minutes, goal, streak, charts, leaderboard and Dhikr. Earlier days stay as they were.
- Dhikr: when all six set dhikr are done, "Today's goal done" shows under the title with six coloured dots lighting up in turn, and the corner circle gets a check and a soft pulse.
- Reaching a goal fills the screen with that dhikr's colour (أخرى: grey) instead of white.
- Dhikr is silent now (no tap sound, no bell at the goal); a double buzz at halfway (rounded down), one tap every hundred, light taps for the last 10, the strong buzz at the goal.
- The screen stays on while you count; in the phone app the volume buttons count too.
- Phone app: a note every day at 7 pm that the new day has started (switch in the Dhikr panel).

## Web — Dhikr done today
- In the Dhikr panel, each set dhikr gets a check once you reach its goal for the day (sessions add up). The day turns at 7 pm, right after Maghrib. أخرى never gets one.

## Web — Arabic words, in full, with favourites
- The words card on Sit (and the done screen) is Arabic only and always shows the full text, nothing cut, in English too.
- 207 sayings with their sources: Qur'an, sahih hadith, companions and scholars, poetry (al-Mutanabbi, al-Shafi‘i, Shawqi, al-Shabbi…) and Arabic proverbs; plus Qur'an verses fetched online now and then.
- A heart keeps the words you love; Random / Favorites picks from all of them or only yours.
- The English-only quotes are gone.

## Web + Android — Dhikr types and polish
- Dhikr: a colour circle at the top left opens a small panel: Show text and Tap sound switches, then the types — أستغفر الله (300), بسم الله (100), يا لطيف (129), الصلاة على النبي (100), يا حي يا قيوم (174), لا إله إلا الله (100), and أخرى (grey, your own goal). Picking one sets its goal; switching keeps what you counted in History.
- The full text shows above the counter in an Arabic face; the ring, the circle and the taps take the type's colour; the ring glows at every hundred and at the goal. History shows the type's name.
- Start fresh on a set dhikr starts it again at once.
- Tabs slide in from their side; the 10-second settle breathes; finishing a sit glows once; Progress has a This week card (total and best day).
- A light tick on buttons and on each step of the time ruler (Android; needs the new app version, which installs itself).
- One Arabic font (IBM Plex Sans Arabic) for all Arabic text in the interface.

## Web — calmer Background sheet
- One sliding row of topics, then Saved / Favorites and a single "Download pack" button (New photo removed).
- Topic names in Arabic.

## Web — top-rated HD photos, favorites, history folds
- Back to featured pictures only (Wikimedia's best rated), and only big ones (3000 px and up). The photo is shown at the size that covers your screen pixel for pixel, so it's always sharp; tiles use bigger previews.
- Islamic: mostly the featured mosques again; hand-picked Mecca, Medina and Al-Aqsa photos come in now and then (one per pack).
- Hearts on photos and a Favorites view; favorites are never pushed out.
- "Download pack": up to 8 photos.
- Progress: History folds away (tap its title); Focus remembers.
- Photos no longer filtered by screen shape (that brought weaker photos); the tiles still preview each photo in this screen's shape.

## Web + Android — photos that fit each screen, holy places, save in HD
- Each device shows only background photos in its own shape: tall on the phone, wide on the laptop, the tablet as you hold it (it switches when you turn it). New photos are fetched in that shape.
- The Islamic topic now brings Masjid al-Haram and the Kaaba, the Prophet's Mosque in Medina, and Al-Aqsa with the Dome of the Rock, mixed with other mosques.
- "Save photo in HD" in Background: the phone saves to Pictures › Focus (gallery), the laptop to Downloads. Needs the new Android app version (it updates itself).
- Fix: older saved photos used picture sizes Wikimedia no longer serves; they're moved to working sizes.

## Web — pause, cleaner controls, no text selection
- Pause: tap the big circle to pause or go on (follows on linked devices); hold it to end. When time is up it turns into a check.
- −5 and +5 are small circles beside it; the big one takes your label's colour. Thinner ring, lighter clock.
- "Ends at 3:45 pm" under the countdown.
- Dhikr: a light buzz at every hundred. A long hold counts once, like a tap.
- A long press anywhere selects no text and opens no menu (typing fields still work).
- Deeper, even veil over the photo behind Deep focus.

## Web — one app on all your devices
- A running sit counts in Today and the total minute by minute, the same on every linked device.
- Leaderboard › You lists your linked devices with when each was last open; remove ones you don't use.
- The words card keeps the same words until you tap it or 10 minutes pass.
- Calmer Sit page on phones while a sit runs: the words shrink to one line, the settings button hides, the ring fits short screens. The header no longer runs under the corner buttons.

## Web — updates itself; shared progress catches up after the background
- Focus checks for a newer version and switches to it when you open or leave the app (never during a sit). The phone and laptop apps load this page, so they update too.
- Linked devices re-read each other's sits when Focus comes back to the front and every 2 minutes.

## Web — timer on the Sit page, Deep focus, shared progress
- A running sit now shows on the Sit page as a ring (empties as time runs out, fills when counting up), with − 5 min, Hold to end and + 5 min. The rest of the app stays usable; other tabs show a small timer bar.
- "Deep focus" opens the full-screen timer, with your background photo and a Hide/Show photo button.
- Time's up and linked devices never take over the screen.
- Linked devices share progress: total time, streak, charts and history include sits from all of them. Deleting a sit from History hides it on all of them.

## Web — use the app while a sit runs
- "Use the app" on the timer shrinks it to a bar above the tabs; Dhikr, label and tabs stay usable. Tap the bar to go back.
- Your background photo now shows behind the running timer.
- The Dhikr goal white screen now works with a background photo too.
- New "Islamic" background topic: mosque photos from Wikimedia Commons featured pictures.

## Web (2026-11-23): linked devices
- Devices with the same name share one live timer: start, change (+5/−5) or end a sit on one, and the others follow within a second. A session is saved once, by the device you end it on.
- Every device already on the leaderboard keeps working as it is. A new device that wants a name already in use needs a code from one of that name's devices (Leaderboard › Add a device; works once, for 10 minutes). No limit on how many devices link.
- Names are fixed once linked; to use another name, leave the leaderboard and join again.

## Android app (2026-11-22): nothing sensitive
- Focus no longer asks for Accessibility, Usage access, location or system settings, so Google Play Protect has nothing to block.
- Removed with them: the App Time page (limits, block screens, open hours, bedtime, reports, streaks, nightly summary), website blocking, the prayer reminder screen, the gray screen and the App Time widget.
- Kept: the Sit timer and bells, Dhikr, Progress, the leaderboard, backups, themes, Arabic, the mini window, updates from inside Focus, and the line at the top during a sit (now just under the status bar, using "Display over other apps").

## Android app (2026-11-22): Focus only touches the apps you watch
- The prayer reminder, the gray screen and the sit line at the top now only appear over the apps on your watch list (and the line on the home screen). Banking and every app you haven't added are left completely alone.
- Without Focus's Accessibility setting there is no top line any more, because Focus can't tell which app is open.

## 2026-11-13: App Time stages 5 to 8, Arabic
- This week on App Time: time saved against your usual use, days in a row inside your limits, a bar per day (red on days you went over a limit), and this week against last week.
- Shrink limits every week (5, 10 or 20%, never below 10 minutes).
- Nightly summary: one quiet notification at 10 PM (you can change the time or turn it off).
- Home screen widget: time left on the apps you limit.
- Websites: Facebook, Instagram and TikTok can be closed in every browser.
- Gray screen at bedtime and after half an app's limit (needs a one-time setup from a computer: "Gray screen setup" in the Focus folder).
- Arabic: Settings > Language. The whole app, the block screens, notifications and the widget, right to left.

## Web 1.5.0 (2026-11-13): Leaderboard
- Progress has a switch at the top: My progress or Leaderboard.
- One board for everyone who uses Focus. Join by typing your name; the same name on several devices adds up as one person.
- Today or this week (from Monday), with each person's days in a row. Only names and daily focus minutes are shared.

## Android app (2026-11-13): your own prayer times
- The five prayer times are a list. Change any time to match your mosque; Focus keeps that difference (say +3 min) every day. The ↺ button goes back to the calculated time.

## Android app (2026-11-13): prayer reminder
- Prayer time is now a reminder, not a block: at each adhan, whatever app you're in stops with "Time for Asr" until you tap "I understand", then it carries on. One tap per prayer.
- It works with Track only too, and covers every app, not only watched ones.
- Prayer times follow your location (rough location, refreshed at most every 6 hours when you open Focus). Without location, Focus uses the city that matches your phone's time zone. The method (JAKIM, Egyptian, Umm al-Qura, Gulf, Turkey, Karachi, MWL, ISNA) is the one used in the nearest listed city.

## Android app (2026-11-13): App Time, stage 4
- Open hours per app: tap a watched app, then Add hours (for example Snapchat only 7 to 8:30 AM and 6 to 9 PM). Outside them the app shows a block screen saying when it opens.
- Bedtime: watched apps stay closed overnight (11 PM to 6 AM by default).
- Prayer times: watched apps close at each adhan for 10 to 30 minutes. Times are calculated on the phone for Kuala Lumpur (JAKIM), Khartoum, Makkah (Umm al-Qura) or Cairo; today's times show on the page.
- Emergency unlocks also work on these block screens (15 minutes).
- With a delay set, turning off or changing bedtime, prayer times or an app's hours waits for the delay too.

## Android app (2026-11-13): PIN removed
- The PIN to pause limits is gone, from the App Time page and the block screen.

## Android app 1.8 (2026-11-13): App Time, stage 3
- Unlock 5 more minutes from the block screen, after waiting 30 seconds or typing a sentence (or not at all).
- Emergency unlocks: 15 minutes with no questions, 1, 3 or 5 per week.
- Break before reopening: a limited app stays closed for 5, 10 or 15 minutes after you leave it.
- Delay before loosening: lowering or removing limits, turning on Track only or weakening any rule takes effect only after 10 minutes to an hour. Tightening is instant.

## 1.4.0 (2026-11-13)
- Theme: Dark or Light (Progress › Settings).
- Background photos: pick a topic (Nature, Animals, Birds, Flowers, Sea, Night sky, Forest), get one photo or download 8. Photos come from Wikimedia Commons' featured pictures (Picsum/Unsplash as a backup), with the photographer credited; downloaded photos work offline.

## Android app 1.7 (2026-11-13): App Time, stage 2
- Daily limit per watched app (tap the app on the App Time page): 10 minutes to 2 hours.
- When an app's time is up, a full block screen covers it until tomorrow; Back and "Close it" go to the home screen.
- Track only switch: keep the numbers, block nothing.
- Uses the same Accessibility permission as the top line. It only sees which app is open, and sets one timer per opened app, so it costs almost no battery.

## 1.3.0 (2026-11-13)
- Labels: one small chip at the top left of Sit. Tap it to choose a label, add one with its own color, or delete one. Someone new starts with Study, Work and Reading.
- Sit shows only the time and Start; bell sound, interval bell and count up/down moved to the settings button next to Start.

## Android app 1.6 (2026-11-13)
- Mini button opens Focus in the phone's own floating window (Xiaomi's, Samsung's…) when the phone allows it; otherwise Focus's own mini window.
- Focus's own mini window keeps its shape when you resize it, and everything inside grows and shrinks with it. Pull the line at the bottom down (or up) for full screen; the expand button is gone.
- The top line is thicker, so you can see it at a glance.
- Dhikr: History moved to a button at the top; no Undo; no instructions while counting — just the counter.

## Android app 1.5 (2026-11-13)
- Silence button during a sit (top left, and in the mini window): mutes the bells and the ticking; vibration stays.
- The top line now disappears whenever Focus is open.
- The mini window lays itself out again after you resize it.

## Android app 1.4 (2026-11-13)
- Mini window looks like Xiaomi's floating windows: one surface in the page's color (white at a Dhikr goal), three dots on top to move it, a curved corner to resize it.
- A line at the bottom of the mini window: tap it or swipe it up to open the full app.
- Opening Focus in Xiaomi's own floating window (or split screen) switches it to the small timer / counter view by itself.

## Android app 1.3 (2026-11-13)
- Line at the top of the screen now draws over the status bar, through Focus's Accessibility service (which reads nothing on screen). It redraws only when it would move a pixel, and never with the screen off.
- Mini window opens small (Sit timer or Dhikr) and can be resized from its bottom-right corner; it remembers the size.
- Dhikr vibration goes through Android itself: a strong tap on each of the last 10, a double buzz at the goal.
- New Tick sound: a soft tick-tock every second while the sit runs (with the Ring bell at the start and end).
- Dhikr history moved behind a History button, so the Dhikr screen is only the counter.
- The Urge screen is removed completely, along with its "urges beaten" count on Progress.

## Android app 1.2 (2026-11-13): App Time, stage 1
- New App Time page (Android): minutes and number of opens per app today, read from Android's own usage records.
- Pick which apps to watch; add or remove any app, with search.
- Settings › App Time page switch hides the page completely.
- Needs "Usage access", which the page walks you through. Everything stays on the device.

## Android app 1.1 (2026-11-13)
- Line at the top of the screen: while a sit runs and Focus is closed, a thin line across the top shrinks as time passes (grows when counting up) and turns amber when time is up.
- Mini window: Focus floats in a small window over your other apps. Drag it by its top bar; tap anywhere in it to count Dhikr; ✕ closes it, ⤢ opens the full app.
- Both need "Display over other apps", which Focus asks for once.

## 1.2.0 (2026-11-13)
- Dhikr: the last 10 taps before your goal vibrate; the goal itself gives a longer buzz.
- Dhikr: reaching the goal turns the whole screen white until Start fresh; extra counts show big as +1, +2… with the goal and total underneath.
- History times in 12-hour format (9:13 PM).
- Phones: the Sit screen no longer slides sideways; the bell choices wrap to fit.
- Android app: the status-bar area turns white with the screen.

## Android app 1.0 (2026-11-12)
- Focus as a real Android app: live countdown in the notifications and on the lock screen (status-bar chip on Android 16).
- Start, interval and end bells ring in your chosen sound even when Focus is closed or the screen is off.
- Screen stays on during a sit; automatic backups to Download › Focus backups.
- Updates itself: new app versions are offered inside the app.

## 1.1.0 (2026-11-12)
- Installable web app (PWA) with offline support and automatic updates.
- Desktop "island" pill: close button and line-only mode.
- ±5 minutes on a running timer.
- Automatic backups.
- Chart axis shows minutes and hours properly (e.g. `1h 15m`).

## 1.0.0
- First release: timer with bells, labels, overtime in 5-minute blocks, dhikr counter with history, urge screen, progress charts, wisdom quotes.
- Windows desktop app with a mini window, tray and notifications.
