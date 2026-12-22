# LAN Shooter 4.10

[Download LAN Shooter v4.10 for Android](https://github.com/Chaithreshp/LAN-Shooter/raw/main/downloads/LAN-Shooter-v4.10.apk) · [Releases](https://github.com/Chaithreshp/LAN-Shooter/releases)

Install the signed APK on each Android device. Update the host and guests to 4.10 for the full movement changes. The previous eight-character service remains available for older builds. This version retains the signing certificate used by 4.9. Tap the pilot name on the home screen to rename yourself.

## Offline Solo Play

Tap Solo Play on the home screen. Choose an arena, mode, kill limit and 1–7 bots. Tap Play offline. The match runs entirely on the device without an account, server, room code or Wi-Fi connection. Teams mode divides players between the two sides.

Use the match exit button or Android Back to pause. Choose Resume or End match. Switching apps pauses solo play while Android keeps the game in memory. A completed round restarts automatically.

## Movement in 4.9

Host movement, aim and camera are drawn between 20 ms physics ticks. The network sender and guest renderer share one numbered input timeline. The host sends movement direction, vertical speed and timing in additional snapshot records. A receiver can follow the same gravity, jet and wall rules between packets. Prediction stops after 60 ms on a local link or 300 ms on the internet relay. Stale positions can still need correction after a turn or a network interruption.

SmoothTest simulates steady horizontal movement at 60, 90 and 120 Hz. Its three columns report the host viewing itself, the host viewing a guest, and a guest viewing the host. It measures game coordinates, excluding Android display, touch latency and actual network transmission. The simulated packet intervals vary from 20 to 40 ms locally and 120 to 260 ms for the relay. The strict test checks for repeated positions and excessive variation in step distance after warmup.

## Online
Choose Create room, select your arena, mode and kill limit, then create the room. Tap the code to copy it. Share it only with intended players. Friends select Join room and enter the four digits or tap Paste code, then Join room. The lobby shows the roster, host and your own slot. Tap Write a message to send a message to everyone. Tap History for up to 24 recent messages. Messages are limited to 90 UTF-16 units. Everyone in the lobby can read them. Avoid personal information.

Only the host can start, with two to eight participants. Start match locks the roster. The host phone runs gameplay. If Android suspends it, guests may see a waiting screen. Return within five minutes of the last successful connection. Switching apps keeps the room available during that window. Confirming Close room ends the match for everyone. For best responsiveness keep the host active. A force stop, device restart or network failure can still interrupt gameplay.

## Changes in 4.8

The guest overlay and scoreboard performance counters are removed. Use Exit game or Android Back on the home screen to open the exit panel. In a match the exit icon opens a confirmation. Closing a hosted room disconnects everyone. Guests can leave individually.

Room codes are short invitations. Check the roster before starting. New codes are chosen from 1000 through 9999 and reserved atomically. The host and guest session tokens are separate from the code. Run node tests/codes.mjs with Node 24 to check room allocation locally.

During an online match, guests try local UDP discovery on port 39877. The first room packets exchange a temporary per-player key via HTTPS. Direct packets include an HMAC and a sequence number. Local gameplay packets are not encrypted. Use a trusted Wi-Fi network. The HTTPS service still handles membership, chat, recovery and fallback. Discovery is best effort. A failed handshake, network change or suspended phone can leave the match on the relay.

The host renders guest motion between messages, accounting for gravity, jet thrust and terrain. Late guest gunfire can use up to 300 ms of target history. The host checks collisions along accelerated projectile paths and credits elapsed cooldown for delayed bursts. An amber health bar segment on the guest is a local damage estimate which expires or reconciles against host HP. A confirmed hit can differ from a predicted hit. Only host results change score and deaths.

Guest firing draws local projectiles and muzzle flash, plays the shot sound and displays predicted ammo immediately. The host tracks numbered shots and enforces fire rate, ammo, reloads, hits and damage. Each guest packet can include up to three recent firing angles when the pickup key field is free. During longer delays, older shots in the same burst can share an angle. The host limits the queue to 12 shots. The visual trajectory can differ from the confirmed result, especially against moving targets. Grenades and explosions still use host updates.

Both LAN and online play use numbered guest movement steps. The guest simulates touch input every 20 ms and renders fractional movement between steps. The host starts the guest from a synchronized position, applies each received step at most once and returns the last processed step and vertical speed. The guest replays newer steps locally and eases any remaining correction into the camera view.

The 34-byte input includes 17 bytes of recent movement. Runs of repeated commands allow up to 60 steps to fit. Longer network interruptions or rapidly changing inputs can exhaust this history and cause corrections. Local motion pauses after two seconds without a fresh snapshot. Other players and combat still depend on the host connection. Older hosts use the previous prediction method.

The host decides damage, pickups and scoring. Up to four parallel HTTPS exchanges with ordering checks reduce waiting on slow responses. A slow network can still cause noticeable corrections. Online recovery uses a private session token in app preferences and the relay's latest match snapshot. A process restart can lose recent actions and transient timers. The Android activity retains an active online match across recreation. LAN still requires a reachable host.

## LAN
Use the same Wi-Fi network or hotspot with device-to-device communication enabled. Choose Host LAN, select settings, and open the room. Others select Join LAN. The match begins automatically. No internet service or lobby code is needed. LAN uses local TCP and UDP port 39876 with Android service discovery.

## Code and tests
The Android Gradle project targets JDK 17, Gradle 8.9 and SDK 35. Run gradle :app:assembleDebug for development. The supplied APK used ECJ, D8, aapt, zipalign and apksigner. Signing credentials are excluded. Debug builds cannot update the signed release.

The live relay already handles these rooms. For a separate deployment use relay/index.js as a Cloudflare ES module Worker with D1 bound as DB and set URL_ROOM in Match.java to its /v48 endpoint. Tables initialize automatically. The /room path serves legacy clients. Chat is sent over HTTPS and stored on the relay. Explicit host exit clears messages. Orphaned room records are cleaned up during later room creation.

For desktop integration tests with a JDK run

    javac -encoding UTF-8 -d out tests/*.java app/src/main/java/in/lanshooter/arena/Match.java
    java -ea -cp out in.lanshooter.arena.SoloTest
    java -ea -cp out in.lanshooter.arena.LocalTest
    java -ea -cp out in.lanshooter.arena.LobbyTest

LobbyTest uses the live relay. Base64.java is a desktop test shim only.

Additional tests, run after compiling as above

    java -ea -cp out in.lanshooter.arena.Combat
    java -ea -Dstrict=true -cp out in.lanshooter.arena.SmoothTest
    java -ea -cp out in.lanshooter.arena.MotionTest
    java -ea -cp out in.lanshooter.arena.PaceTest
    java -ea -cp out in.lanshooter.arena.ReplayTest
    java -ea -cp out in.lanshooter.arena.FireTest
    java -ea -cp out in.lanshooter.arena.SyncTest
    java -ea -cp out in.lanshooter.arena.PlayTest
    java -Drelay=true -ea -cp out in.lanshooter.arena.PlayTest
    java -ea -cp out in.lanshooter.arena.PauseTest

ReplayTest checks delayed and duplicated packets across four arenas. PlayTest drives a guest over loopback and the live room service. PauseTest uses the live relay and intentionally waits 36 seconds before checking recovery.

SyncTest checks delayed damage, host motion between packets and direct packet validation. PlayTest uses loopback sockets for LAN and the direct data path within a live online room. The relay option disables the direct path. Tests require a network connection for live rooms.
