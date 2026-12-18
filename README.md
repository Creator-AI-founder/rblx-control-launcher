# RBLX Control

An independent Android launcher and customizable on-screen controller experiment for Roblox.

This repository is standalone. It has no dependency on or integration with NEXOVARA.

## Current MVP
- Detects the official Roblox Android package (com.roblox.client).
- Launches Roblox from a dedicated dashboard.
- Requests Android's display-over-other-apps permission.
- Shows a movable floating controller panel with a virtual joystick and A/B/X/Y buttons.
- Provides a basic controller editor screen and adjustable visual settings.

## Compatibility note
The floating controller is currently a visual overlay prototype. Android does not automatically route touches from an overlay into another app. This MVP does not inject input into Roblox, modify Roblox, automate gameplay, or bypass Roblox/Android protections. Actual input mapping requires separate compatibility and policy testing, using permitted Android APIs and Roblox-supported options.

## Build
1. Open this repository in Android Studio.
2. Let Gradle sync.
3. Run the app configuration on an Android device (Android 8.0+).
4. Grant overlay permission when prompted.

## Tech
- Kotlin
- Jetpack Compose
- Android WindowManager overlay
- Gradle Kotlin DSL

Package: com.creatorai.rblxcontrol

## Roadmap
- [x] Android project foundation
- [x] Roblox package detection and launch
- [x] Basic dashboard and controller editor UI
- [x] Floating visual controller prototype
- [ ] Persist and export multiple layouts
- [ ] Per-control drag/resize editor
- [ ] Device compatibility testing
- [ ] Evaluate permitted input integration without modifying Roblox

No license has been added yet.