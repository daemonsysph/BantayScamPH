# BantayScam PH

An independent Android community project by DaemonSysPH. BantayScam screens
suspicious calls, gives people control over what they block, and helps them
prepare a report for the National Telecommunications Commission (NTC).

## Status

Phase 0 is a pure build and a developer-only closed test. No Google Play
registration yet, no sign-in, no uploads to DaemonSysPH.

The app checks a Philippine phone number against a bundled, MIT-licensed
community list (PH Scam DB by WG Technology Labs). It runs entirely on device.
The database is frozen for this build: the upstream revision is recorded in the
app and in `app/src/main/assets/data/ph-scam-db.json`, so you can see exactly
what a build contains.

Call screening, the shared blocklist, Google sign-in, community evidence
uploads, and the NTC complaint draft stay out until the funding goal and the
feature release checks pass. The [beta page](https://daemonsys.com/bantayscam/)
explains what the funding covers and how reported data is handled. The waitlist
is open there.

## The build

- Kotlin and Jetpack Compose, Android 10 and later
- Application ID `com.daemonsys.bantayscam`, display name `BantayScam PH`
- Bundled lookup data: `app/src/main/assets/data/ph-scam-db.json`, with its MIT
  license in `app/src/main/assets/data/PH_SCAM_DB_LICENSE.txt`
- Input is normalized to E.164 before lookup, so `0917 123 4567`,
  `+63 917 123 4567`, and `9171234567` resolve to the same entry
- Landlines must include their area code; incomplete numbers are rejected with
  a reason rather than guessed
- Nothing is uploaded. There is no network permission and no account

## What the list can and cannot say

The bundled entries carry a caution verdict from community reports, not a
legal finding. A number that is not listed is not necessarily safe: the list
is not complete, caller numbers can be spoofed, and numbers can be reassigned.
The app says this on the result screen.

## Data updates

To refresh the bundle, replace `app/src/main/assets/data/ph-scam-db.json` with a
new export from PH Scam DB, keep the `source`, `license`, and `upstreamGeneratedAt`
fields accurate, update `count`, then rebuild. The bundled license file must
travel with the data.

## Privacy

## Privacy

- No contact list upload, no ads, no data sale
- The bundled dataset is public and MIT-licensed; it contains no reporter identities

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
