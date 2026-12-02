# Changelog

Note the first digit of every adapter version corresponds to the major version of the Chartboost Mediation SDK compatible with that adapter. 
Adapters are compatible with any Chartboost Mediation SDK version within that major version.

All official releases can be found on this repository's [releases page](https://github.com/ChartBoost/chartboost-mediation-android-adapter-unity-ads/releases).

## Table of Contents
- [Mediation 5](#mediation-5)
- [Mediation 4](#mediation-4)

## Mediation 5

### 5.4.22.0.1
- This version of the adapter has been certified with Unity Ads SDK 4.22.0.
- Migrated to the new Unity Ads APIs (`InitializationConfiguration`, `InterstitialAd`, `RewardedAd`, `BannerAd`); deprecated Unity Ads APIs are no longer used.
- `UnityAdsAdapterConfiguration.debugMode` now sets the Unity Ads log level at initialization and only takes effect if set before the Unity Ads SDK is initialized.
- Unity Ads privacy settings set directly through `MetaData` (e.g. `gdpr.consent`, `privacy.consent`, `pipl.consent`) are no longer read by Unity Ads once this adapter initializes it. Use `UnityAdsAdapterConfiguration.setGdprConsentOverride` / `setPrivacyConsentOverride`, or the `UnityAds.userConsent` / `userOptOut` / `nonBehavioral` setters instead.

### 5.4.22.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.22.0.

### 5.4.21.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.21.0.

### 5.4.20.1.0
- This version of the adapter has been certified with Unity Ads SDK 4.20.1.

### 5.4.20.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.20.0.

### 5.4.19.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.19.0.
- Requires Kotlin 2.1.

### 5.4.18.1.0
- This version of the adapter has been certified with Unity Ads SDK 4.18.1.

### 5.4.18.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.18.0.

### 5.4.17.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.17.0.

### 5.4.16.6.0
- This version of the adapter has been certified with Unity Ads SDK 4.16.6.

### 5.4.16.5.0
- This version of the adapter has been certified with Unity Ads SDK 4.16.5.

### 5.4.16.4.0
- This version of the adapter has been certified with Unity Ads SDK 4.16.4.

### 5.4.16.3.0
- This version of the adapter has been certified with Unity Ads SDK 4.16.3.

### 5.4.16.2.0
- This version of the adapter has been certified with Unity Ads SDK 4.16.2.

### 5.4.16.1.0
- This version of the adapter has been certified with Unity Ads SDK 4.16.1.

### 5.4.16.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.16.0.

### 5.4.15.1.0
- This version of the adapter has been certified with Unity Ads SDK 4.15.1.

### 5.4.15.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.15.0.

### 5.4.14.2.0
- This version of the adapter has been certified with Unity Ads SDK 4.14.2.

### 5.4.12.5.0
- This version of the adapter has been certified with Unity Ads SDK 4.12.5.

### 5.4.12.4.0
- This version of the adapter has been certified with Unity Ads SDK 4.12.4.

### 5.4.12.3.0
- This version of the adapter has been certified with Unity Ads SDK 4.12.3.

### 5.4.12.2.0
- This version of the adapter has been certified with Unity Ads SDK 4.12.2.

### 5.4.12.1.0
- This version of the adapter supports Chartboost Mediation SDK version 5.+.

## Mediation 4

### 4.4.12.4.0
- This version of the adapter has been certified with Unity Ads SDK 4.12.4.

### 4.4.12.3.0
- This version of the adapter has been certified with Unity Ads SDK 4.12.3.

### 4.4.12.2.0
- This version of the adapter has been certified with Unity Ads SDK 4.12.2.

### 4.4.12.1.0
- This version of the adapter has been certified with Unity Ads SDK 4.12.1.

### 4.4.12.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.12.0.

### 4.4.10.0.1
- Perform initialization on `IO` to help reduce potential ANR issues.

### 4.4.10.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.10.0.

### 4.4.9.3.0
- This version of the adapter has been certified with Unity Ads SDK 4.9.3.

### 4.4.9.2.1
- Fix memory leaks that could occur when fullscreen ads are shown from an `Activity`.
- Add function allow publishers to set a boolean consent value for the Unity Ads SDK consent info.

### 4.4.9.2.0
- This version of the adapter has been certified with Unity Ads SDK 4.9.2.

### 4.4.9.1.0
- This version of the adapter has been certified with Unity Ads SDK 4.9.1.

### 4.4.8.0.2
- Updated to handle recent AdFormat changes.

### 4.4.8.0.1
- Guard against multiple continuation resumes wherever possible.

### 4.4.8.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.8.0.
- Added onPartnerAdImpression to banners.

### 4.4.7.1.1
- Guard against multiple continuation resumes wherever possible.

### 4.4.7.1.0
- This version of the adapter has been certified with Unity Ads SDK 4.7.1. 

### 4.4.6.1.1
- Added onPartnerAdImpression call.

### 4.4.6.1.0
- This version of the adapter has been certified with Unity Ads SDK 4.6.1.

### 4.4.6.0.1
- Updated the dependency on Chartboost Mediation SDK to 4.0.0.

### 4.4.6.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.6.0.

### 4.4.5.0.1
- Updated the dependency on Chartboost Mediation SDK to 4.0.0.

### 4.4.5.0.0
- This version of the adapter has been certified with Unity Ads SDK 4.5.0.

### 4.4.4.1.1
- Updated the dependency on Chartboost Mediation SDK to 4.0.0.

### 4.4.4.1.0
- This version of the adapter has been certified with Unity Ads SDK 4.4.1.
