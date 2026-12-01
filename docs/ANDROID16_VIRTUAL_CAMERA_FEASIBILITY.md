# Android 16 Virtual Camera — feasibility assessment

Date: 2026-11-30

## Product requirement

VCam is intended to publish frames decoded from a user-selected local video as a camera source that camera clients can discover through Android camera APIs. A local player/preview alone does not satisfy this requirement.

## What the Android platform documents

Android's platform implementation describes a Virtual Camera pipeline with four parts:

1. Virtual Camera Service, implementing the camera HAL.
2. VirtualDeviceManager in the system process.
3. A Virtual Camera Owner/producer that supplies frames.
4. Consumer applications using Camera2, CameraX, NDK camera, or camera1.

The producer supplies frames through Surface infrastructure. This is not equivalent to drawing a video in an ordinary Activity.

References:
- AOSP Virtual Camera design: https://android.googlesource.com/platform/frameworks/av/+/main/services/camera/virtualcamera/README.md
- VirtualDeviceManager API: https://developer.android.com/reference/android/companion/virtual/VirtualDeviceManager
- AOSP VirtualDeviceManager sample: https://android.googlesource.com/platform/development/+/android16-qpr2-release/samples/VirtualDeviceManager/

## Android 15/16 constraints

AOSP documents virtual-camera support as part of the VirtualDeviceManager feature set (introduced in Android 15). Creating a virtual camera is performed by a VirtualDevice owner using VirtualDeviceManager APIs and a VirtualCameraConfig. The framework API is guarded by privileged/system-level capabilities, including CREATE_VIRTUAL_DEVICE in the platform API. A normal third-party APK cannot assume it can obtain this permission.

The Android 16 AOSP sample's setup instructions require a rooted userdebug/eng host and installation of the host component as a system app. Therefore, Android 16 version number alone does not prove that a retail Samsung Galaxy S23 firmware exposes this facility to an ordinary app.

## Decision for this repository

- Do not claim that this repository currently replaces the phone's global camera.
- Do not ship a fake "virtual camera enabled" switch.
- Keep the media preview as a diagnostic component only until a supported producer path is proven on the target firmware.
- Next validation target: inspect device build/firmware capabilities and test the supported AOSP VirtualDeviceManager path in a controlled test environment. If the retail S23 firmware does not grant the required privileged capability, a standalone no-root APK cannot implement this AOSP system virtual-camera path.
- Any framework-hook implementation must be separately evaluated for Android version/app compatibility and must not be used to bypass identity, liveness, or anti-fraud checks.

## Acceptance criteria before calling VCam functional

1. App opens reliably on the target device.
2. User selects a local video.
3. A supported camera client in a controlled test app discovers a virtual camera through Android camera APIs.
4. The client receives moving frames from the selected video, not only a preview surface inside VCam.
5. Lifecycle, rotation, orientation, frame format, and release behavior are tested.
6. Compatibility claims are limited to devices and apps actually tested.
