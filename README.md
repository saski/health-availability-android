# Health Context Android

`health-context-android` is the Android companion for the Health Context
system. It reads a small, explicit set of Health Connect records on demand and
shows whether each daily domain is available. Its purpose is to make missing
data visible before it is used in a health conversation; it is not a medical
app or a cloud sync service.

The companion repository,
[`health-context-pipeline`](https://github.com/saski/health-context-pipeline),
defines the cross-platform tracking outcome, the daily-context contract, and
the path by which an explicitly enabled summary can be used in ChatGPT Health.

## What the app reads

After you grant the corresponding Health Connect permissions, the app can read
today's or yesterday's:

- steps;
- sleep sessions;
- weight measurements;
- nutrition entries; and
- resting heart-rate measurements.

It reports a domain as available, partial, unavailable, or requiring
permission. No record is treated as zero, and a missing manual nutrition entry
remains an explicit gap rather than an error.

## Privacy boundary

The app reads Health Connect only when you open it and tap **Actualizar**. It
has no Internet permission, does not write Health Connect records, does not
request background or historical read access, and does not read exercise routes
or location. When you explicitly select a folder through Android's system
picker, it can write a foreground-generated Markdown summary only inside that
folder; it has no OAuth credentials or broad Drive access.

## Use it

1. Install the build from Google AI Studio on an Android device with Health
   Connect available.
2. Open **Salud Disponibilidad**.
3. Tap **Conceder permisos** and approve only the five listed read permissions.
4. Tap **Actualizar** to inspect today or yesterday.

An unavailable domain can simply mean that the relevant device was not worn,
has not synchronized, or that no manual entry was made. It is not a diagnosis.

## Development and synchronization

Google AI Studio is the current Android build environment and synchronizes this
repository on `main`. Let a synchronization finish before editing the same files
elsewhere; do not create a second repository from AI Studio. For a change made
locally, commit and push it here, then confirm that AI Studio reports the two
surfaces as in sync.

The local Android SDK, Android Studio, and ADB are intentionally deferred until
the simpler browser-build and device-install path no longer meets the need. The
companion repository documents that decision and the future local setup gate.

## Status

The foreground Health Connect read path has been exercised on a physical
device. Nutrition availability has also been confirmed after a manual Zepp
entry. Automated health-data export and conversational ingestion are not part
of this Android app yet.
