# PROJECT JARVIS — Android starter project

A red/black Android assistant foundation designed for phone-only development and free build workflows.

## Current starter functionality
- Tap-to-speak Hindi speech recognition using Android's speech recognition intent (availability depends on the device/provider).
- Text-to-speech replies.
- Explicit Google and YouTube search commands.
- Launch shortcuts for common installed apps.
- Opens the dialer for a call request; user confirms the call.
- Camera app launch for camera-related requests.
- Accessibility service declaration and a basic swipe helper.
- Red/black native Android interface.

## Important: scope and safety
This is a compilable starter foundation, NOT a finished all-capabilities JARVIS. Camera object recognition, calibrated 20 cm distance measurement, contact lookup, WhatsApp message sending, general-purpose UI automation, long-running wake-word detection, AI model integration, durable memory, and end-to-end task planning still require implementation and device testing.
Android does not allow an ordinary app to bypass the secure lock screen or silently enter the user's PIN. Do not put your PIN in source code or app memory.
The app deliberately does not execute unknown or ambiguous commands.

## Build free using GitHub Actions
1. Create a GitHub repository and upload the contents of this folder.
2. Push to the `main` branch.
3. Open the repository's Actions tab.
4. Run the `Build JARVIS APK` workflow.
5. Download the APK from the workflow artifact.

The workflow uses GitHub-hosted runners. GitHub usage quotas and availability are subject to the account's current limits.

## Phone installation
Download the APK artifact, allow installation from the browser/files app when Android prompts, and install. Android may show a warning because this is a self-built APK. Only install builds from your own repository.

## Requirements
- Android Studio/Gradle-compatible Android SDK for local builds, or GitHub Actions.
- Internet is needed for build dependencies and online search.
- Some speech recognition providers may send audio to their service.
