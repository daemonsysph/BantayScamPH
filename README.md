# BantayScam PH

An independent Android community project by DaemonSysPH. BantayScam screens
suspicious calls, gives people control over what they block, and helps them
prepare a report for the National Telecommunications Commission (NTC).

## Status

Phase 1 is a public Android preview on Google Play, in development. The
preview ships one working feature: prepare and review an NTC complaint draft
and open it in your email app. No sign-in, no uploads to DaemonSysPH.

Call screening, the shared blocklist, Google sign-in, and community evidence
uploads stay off until the funding goal and the feature release checks pass.
The [beta page](https://daemonsys.com/bantayscam/) explains what the funding
covers and how reported data is handled. The waitlist is open there.

## The build

- Kotlin and Jetpack Compose, Android 10 and later
- Application ID `com.daemonsys.bantayscam`, display name `BantayScam PH`
- Firebase Authentication, Firestore, and Storage carry the funded community
  features; the backend stays private
- Screening uses an exact-number lookup against the server. The full
  blocklist never ships in the APK, and a failed or expired lookup lets the
  call ring.

## NTC reporting

For a suspected scam text, the app opens a complaint draft addressed to the
NTC with your screenshot attached. You review it, add any ID they ask for,
and send it from your own Gmail. The
[official NTC form](https://ntc.gov.ph/text-spam-spam-report/) remains the
fallback. Nothing in the draft goes to DaemonSysPH.

## Privacy

- No contact list upload, no ads, no data sale
- Reports stay anonymous to other users; your name is not published with a flag
- Evidence is kept only while the report is under review, then removed
- The privacy notice ships in English and Filipino, with account deletion in
  the app and on the web
- Before shared reports go live, the data processing registers with the
  National Privacy Commission under RA 10175

## License

The Android client is published under GPL-3.0-only. The production backend,
moderation tools, database, and credentials stay private, and forks use their
own Firebase projects.

Attribution preserved per GPLv3 section 7(b): "Based on BantayScam PH,
created by DaemonSysPH · Al Francis Gabriel Bolima".

## Support

BantayScam PH is a non-profit for starters. It is a solo project with no
employees, and support covers the concrete costs: the Google Play
registration, the always-on lookup service, private evidence storage, and the
time it takes to read every report.

The core features, the NTC complaint draft and the call screening that comes
with the shared blocklist, stay free. If the project outgrows what volunteer
time and small support can carry, the funding model gets re-analyzed before
anything changes, and what changes is explained on the
[beta page](https://daemonsys.com/bantayscam/) before it happens. Any move
toward commercialization goes to a user vote, and the vote can stop it.

If BantayScam PH is useful to you, [buy me a coffee](https://buymeacoffee.com/daemonsys).
