# BantayScam PH - known upload follow-ups

## Native debug symbols warning (KNOWNN ISSUE - benign, ignore for now, fix next time)

Play Console warning on the release AAB:
  "This App Bundle contains native code, and you've not uploaded debug symbols.
   We recommend you upload a symbol file..."

Cause: the AAB ships `libandroidx.graphics.path.so` (and armeabi-v7a/x86/x86_64
variants), pulled in transitively by androidx.compose.ui / ui-graphics
(Compose path rendering). The app itself has NO native code: no src/main/cpp,
no NDK/CMake/externalNativeBuild, no JNI. So the warning is a false positive
relative to our codebase.

Why not fixed now:
- It is a warning, not an error; upload is not blocked.
- The .so files are prebuilt library internals we did not compile, so there
  are no meaningful symbols for us to provide. Uploading a symbol file for a
  library we don't build is not expected/possible.
- The only real lever is removing/downgrading the Compose dependency that
  brings androidx.graphics.path, which risks breaking the UI - not worth it
  for a warning.

Possible next-time fix (only if it ever blocks or becomes noisy):
- Confirm whether a specific Compose/UI version avoids shipping
  androidx.graphics.path, and whether downgrading is safe for the UI.
- Otherwise leave it: documented, understood, benign.

## Other upload blockers (still open)
- Privacy policy URL (console) - candidate https://daemonsys.com/privacy/
- Data safety answers: no data collected / no data shared.
- Store listing: feature graphic (1024x500) + at least 2 phone screenshots.
- Release notes: use <language-code>...</language-code> blocks, tags on their
  own lines, every tag closed, <=500 chars per language, matching the
  listing's languages. See dist/release-notes.txt (single <en-US> block).