# AURUM TV (VLC fork) — Outcome Ledger

Status values: passed / failed / partial / not checked / blocked / conflicting.
CI success is not phone success; rows needing a device stay not checked
until tested on a real phone/TV.

| # | Requirement | Observable proof | Status |
|---|-------------|------------------|--------|
| 1 | Fork of VLC Android 3.7.2 itself, no Flutter, no LibVLC-only, no old AURUM code/package/key | Source tree is VLC 3.7.2 with Aurum changes; package com.aurumtv.player; new key | passed |
| 2 | Name AURUM TV + A-shadow logo in icon, banner, all interfaces | Icon/banner/launcher + home/playlists/player logo | partial |
| 3 | Home interface like prototype: navy/gold, sidebar, Bibliotheque, Tous/Films/Series/Musique, featured gold card, Ajoutes recemment, Bibliotheque audio | AurumHomeActivity layout + screenshot on device | not checked |
| 4 | Player interface: title/quality/audio/subtitles/speed/settings, big controls, seek | VLC player restyled navy/gold + logo; device screenshot | not checked |
| 5 | Listes de lecture: navigation + Lecture aleatoire/Repeter/Lecture automatique toggles | AurumPlaylistsActivity + device screenshot | not checked |
| 6 | Real dynamic content from VLC library/MediaStore, not static images | MediaStore queries in Aurum screens | partial |
| 7 | Real buttons open VLC sections/player/settings | Intents to MainActivity/Search/Preferences/player | partial |
| 8 | Visible focus (frame + scale/glow), targets >= 48dp, D-pad + touch | Selector backgrounds + focus scale; device D-pad test | not checked |
| 9 | Force landscape + fullscreen, responsive, no fixed screen sizes | Manifest landscape all activities; immersive; weights | partial |
| 10 | New package com.aurumtv.player, coexists with official VLC | aapt badging package | passed |
| 11 | User-Agent VLC/<version> LibVLC/<version> by default, user choice wins | PlaylistManager code | partial |
| 12 | GPL/COPYING/notices kept; README unofficial fork + source | Files in repo | passed |
| 13 | New permanent signing key outside repo, tight permissions, secrets in CI | Keystore dir + GitHub secrets | passed |
| 14 | GitHub repo AurumTV-VLC public, source + workflow pushed | Repo + push verified | passed |
| 15 | CI builds universal signedRelease arm64-v8a + armeabi-v7a | CI run + APK lib listing | passed |
| 16 | Release v1.0.0 with APK + SHA256 | Release assets | passed |
| 17 | APK verified: size, SHA-256, badging, ABIs, signing fingerprint, direct link | Verification output | passed |
| 18 | Interfaces inspected (screenshots/emulator/CI); unverified stated | Evidence or explicit gap | not checked |
| 19 | Old AURUM TV deleted only after success (local trash + GitHub repo) | Trash/repo state | not checked |

Counts after CI run 47159396971 success: 8 passed, 5 partial, 6 not checked, 0 failed (19 rows). Device rows remain not checked until real phone/TV trial.
