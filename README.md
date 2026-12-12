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

## Planned background scope (funded phase)

The funded release adds a background component built on Android's
event-driven services rather than a persistent process:

- Auto-scan: incoming calls are screened against the bundled list and,
  once enabled, the private screening service, before the call resolves.
- Block or filter: reject with a reason, or warn with the report category
  and date. The user picks per decision and can always allow a number
  ("Kilala ko 'to") with priority over any flag.
- SMS filtering comes last, either as the default messaging app or a
  notification listener. No automatic SMS replies.

Nothing scans before the user assigns the screening role and accepts the
disclosure that incoming numbers reach the lookup service.

## The build

- Kotlin and Jetpack Compose, Android 10 and later
- Application ID `com.daemonsys.BantayScamPH`, display name `BantayScam PH`
- Bundled lookup data: `app/src/main/assets/data/ph-scam-db.json`, with its MIT
  license in `app/src/main/assets/data/PH_SCAM_DB_LICENSE.txt`
- Input is normalized to E.164 before lookup, so `0917 123 4567`,
  `+63 917 123 4567`, and `9171234567` resolve to the same entry
- Landlines must include their area code; incomplete numbers are rejected with
  a reason rather than guessed
- Nothing is uploaded. There is no network permission and no account

## Building and forking

You need a JDK (17 or newer; the pinned toolchain here is JDK 21), an
Android SDK with platform 36, and git. The Gradle wrapper downloads the
rest.

PowerShell:

    $env:JAVA_HOME = "<jdk home>"
    .\gradlew.bat :app:assembleRelease

Bash:

    export JAVA_HOME="<jdk home>"
    ./gradlew :app:assembleRelease

Release signing reads `local.properties` in the project root (gitignored).
A fork's configuration looks like this:

    sdk.dir=<your Android SDK path>
    storeFile=keystore/my-upload-key.jks
    storePassword=<store password>
    keyAlias=<key alias>
    keyPassword=<key password>

Generate your own upload key before shipping anywhere:

    keytool -genkeypair -v -keystore keystore/my-upload-key.jks -alias my-alias -keyalg RSA -keysize 2048 -validity 10000

Forks use their own signing key and their own Firebase project for the
funded backend features. Nothing in the public client talks to the
DaemonSysPH backend, and the client never asks for credentials.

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

- No contact list upload, no ads, no data sale
- The bundled dataset is public and MIT-licensed; it contains no reporter identities

## License

The Android client is published under GPL-3.0-only (see `LICENSE` and
`NOTICE`). The production backend, moderation tools, database, and
credentials stay private in a separate repository, and forks use their own
Firebase projects.

The split is deliberate and it is the business model: the app and every
offline feature are free and open source. The online services that come
with the funded release, shared reports, call screening, and evidence
handling, run on the proprietary backend and are not part of this
repository.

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
