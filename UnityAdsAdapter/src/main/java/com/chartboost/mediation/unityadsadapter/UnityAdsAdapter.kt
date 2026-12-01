/*
 * Copyright 2023-2026 Chartboost, Inc.
 * 
 * Use of this source code is governed by an MIT-style
 * license that can be found in the LICENSE file.
 */

package com.chartboost.mediation.unityadsadapter

import android.app.Activity
import android.content.Context
import android.util.Size
import com.chartboost.chartboostmediationsdk.ChartboostMediationSdk
import com.chartboost.chartboostmediationsdk.ad.ChartboostMediationBannerAdView.ChartboostMediationBannerSize.Companion.asSize
import com.chartboost.chartboostmediationsdk.domain.ChartboostMediationAdException
import com.chartboost.chartboostmediationsdk.domain.ChartboostMediationError
import com.chartboost.chartboostmediationsdk.domain.PartnerAd
import com.chartboost.chartboostmediationsdk.domain.PartnerAdFormats
import com.chartboost.chartboostmediationsdk.domain.PartnerAdListener
import com.chartboost.chartboostmediationsdk.domain.PartnerAdLoadRequest
import com.chartboost.chartboostmediationsdk.domain.PartnerAdPreBidRequest
import com.chartboost.chartboostmediationsdk.domain.PartnerAdapter
import com.chartboost.chartboostmediationsdk.domain.PartnerAdapterConfiguration
import com.chartboost.chartboostmediationsdk.domain.PartnerConfiguration
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.BIDDER_INFO_FETCH_STARTED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.BIDDER_INFO_FETCH_SUCCEEDED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.CUSTOM
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.DID_CLICK
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.DID_DISMISS
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.DID_REWARD
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.DID_TRACK_IMPRESSION
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.GDPR_CONSENT_DENIED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.GDPR_CONSENT_GRANTED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.GDPR_CONSENT_UNKNOWN
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.GDPR_NOT_APPLICABLE
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.INVALIDATE_STARTED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.INVALIDATE_SUCCEEDED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.LOAD_FAILED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.LOAD_STARTED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.LOAD_SUCCEEDED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.SETUP_FAILED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.SETUP_STARTED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.SETUP_SUCCEEDED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.SHOW_FAILED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.SHOW_STARTED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.SHOW_SUCCEEDED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.USER_IS_NOT_UNDERAGE
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.USER_IS_UNDERAGE
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.USP_CONSENT_DENIED
import com.chartboost.chartboostmediationsdk.utils.PartnerLogController.PartnerAdapterEvents.USP_CONSENT_GRANTED
import com.chartboost.core.consent.ConsentKey
import com.chartboost.core.consent.ConsentKeys
import com.chartboost.core.consent.ConsentManagementPlatform
import com.chartboost.core.consent.ConsentValue
import com.chartboost.core.consent.ConsentValues
import com.chartboost.mediation.unityadsadapter.UnityAdsAdapterConfiguration.adapterVersion
import com.unity3d.ads.BannerAd
import com.unity3d.ads.BannerConfiguration
import com.unity3d.ads.BannerShowListener
import com.unity3d.ads.BannerSize
import com.unity3d.ads.InitializationConfiguration
import com.unity3d.ads.InterstitialAd
import com.unity3d.ads.InterstitialShowListener
import com.unity3d.ads.LoadConfiguration
import com.unity3d.ads.LoadListener
import com.unity3d.ads.LogLevel
import com.unity3d.ads.MediationInfo
import com.unity3d.ads.RewardedAd
import com.unity3d.ads.RewardedShowListener
import com.unity3d.ads.ShowFinishState
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsError
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import java.lang.ref.WeakReference
import kotlin.coroutines.resume

/**
 * The Chartboost Mediation Unity Ads Adapter.
 */
class UnityAdsAdapter : PartnerAdapter {
    companion object {
        /**
         * Key for parsing the Unity Ads game ID.
         */
        private const val GAME_ID_KEY = "game_id"

        /**
         * Unity Ads does not have a "ready" check, so we need to manually keep track of it, keyed by the Unity placement ID.
         */
        private var readinessTracker = mutableMapOf<String, Boolean>()

        // Unity Ads public error codes (gatewayprotocol.v1.PublicErrorCode).
        private const val ERROR_CODE_TIMEOUT = 2
        private const val ERROR_CODE_LOAD_NO_FILL = 52100
        private const val ERROR_CODE_LOAD_NOT_INITIALIZED = 52101
        private const val ERROR_CODE_LOAD_NETWORK = 52105

        /**
         * Convert a Unity Ads load [UnityAdsError] into a [ChartboostMediationError].
         */
        private fun getLoadError(error: UnityAdsError?) =
            when (error?.code) {
                ERROR_CODE_LOAD_NO_FILL -> ChartboostMediationError.LoadError.NoFill
                ERROR_CODE_LOAD_NOT_INITIALIZED -> ChartboostMediationError.InitializationError.Unknown
                ERROR_CODE_LOAD_NETWORK -> ChartboostMediationError.OtherError.NoConnectivity
                ERROR_CODE_TIMEOUT -> ChartboostMediationError.LoadError.AdRequestTimeout
                else -> ChartboostMediationError.OtherError.PartnerError
            }

        /**
         * Convert a Unity Ads show [UnityAdsError] into a [ChartboostMediationError].
         */
        private fun getShowError(error: UnityAdsError) =
            when (error.code) {
                ERROR_CODE_TIMEOUT -> ChartboostMediationError.ShowError.Timeout
                else -> ChartboostMediationError.OtherError.PartnerError
            }

        /**
         * The mediation details reported to Unity Ads.
         */
        private val mediationInfo
            get() = MediationInfo("Chartboost", ChartboostMediationSdk.getVersion(), adapterVersion)
    }

    /**
     * The Unity Ads adapter configuration.
     */
    override var configuration: PartnerAdapterConfiguration = UnityAdsAdapterConfiguration

    /**
     * A map of Chartboost Mediation's listeners for the corresponding load identifier.
     */
    private val listeners = mutableMapOf<String, PartnerAdListener>()

    /**
     * Loaded Unity Ads banners, keyed by load identifier, retained until invalidated.
     */
    private val bannerAds = mutableMapOf<String, BannerAd>()

    /**
     * Initialize the Unity Ads SDK so that it is ready to request ads.
     *
     * @param context The current [Context].
     * @param partnerConfiguration Configuration object containing relevant data to initialize Unity Ads.
     */
    override suspend fun setUp(
        context: Context,
        partnerConfiguration: PartnerConfiguration,
    ): Result<Map<String, Any>> {
        PartnerLogController.log(SETUP_STARTED)

        readinessTracker.clear()

        Json.decodeFromJsonElement<String>((partnerConfiguration.credentials as JsonObject).getValue(GAME_ID_KEY))
            .trim()
            .takeIf { it.isNotEmpty() }
            ?.let { gameId ->
                return suspendCancellableCoroutine { continuation ->
                    fun resumeOnce(result: Result<Map<String, Any>>) {
                        if (continuation.isActive) {
                            continuation.resume(result)
                        }
                    }

                    val configuration =
                        InitializationConfiguration.Builder(gameId)
                            .withContext(context.applicationContext)
                            .withLogLevel(if (UnityAdsAdapterConfiguration.debugMode) LogLevel.DEBUG else LogLevel.INFO)
                            .withMediationInfo(mediationInfo)
                            .build()

                    UnityAds.initialize(configuration) { error ->
                        if (error == null) {
                            PartnerLogController.log(SETUP_SUCCEEDED)
                            resumeOnce(Result.success(emptyMap()))
                        } else {
                            PartnerLogController.log(
                                SETUP_FAILED,
                                "Error: ${error.code}. Message: ${error.message}",
                            )
                            resumeOnce(
                                Result.failure(
                                    ChartboostMediationAdException(ChartboostMediationError.InitializationError.Unknown),
                                ),
                            )
                        }
                    }
                }
            } ?: run {
            PartnerLogController.log(SETUP_FAILED, "Missing game_id value.")
            return Result.failure(ChartboostMediationAdException(ChartboostMediationError.InitializationError.InvalidCredentials))
        }
    }

    /**
     * Get a bid token if network bidding is supported.
     *
     * @param context The current [Context].
     * @param request The [PartnerAdPreBidRequest] instance containing relevant data for the current bid request.
     *
     * @return A Map of biddable token Strings.
     */
    override suspend fun fetchBidderInformation(
        context: Context,
        request: PartnerAdPreBidRequest,
    ): Result<Map<String, String>> {
        PartnerLogController.log(BIDDER_INFO_FETCH_STARTED)
        PartnerLogController.log(BIDDER_INFO_FETCH_SUCCEEDED)
        return Result.success(emptyMap())
    }

    /**
     * Attempt to load a Unity Ads ad.
     *
     * @param context The current [Context].
     * @param request An [PartnerAdLoadRequest] instance containing relevant data for the current ad load call.
     * @param partnerAdListener A [PartnerAdListener] to notify Chartboost Mediation of ad events.
     *
     * @return Result.success(PartnerAd) if the ad was successfully loaded, Result.failure(Exception) otherwise.
     */
    override suspend fun load(
        context: Context,
        request: PartnerAdLoadRequest,
        partnerAdListener: PartnerAdListener,
    ): Result<PartnerAd> {
        PartnerLogController.log(LOAD_STARTED)
        readinessTracker[request.partnerPlacement] = false

        return when (request.format) {
            PartnerAdFormats.BANNER -> loadBannerAd(context, request, partnerAdListener)
            PartnerAdFormats.INTERSTITIAL, PartnerAdFormats.REWARDED -> loadFullscreenAd(request, partnerAdListener)
            else -> {
                PartnerLogController.log(LOAD_FAILED)
                Result.failure(ChartboostMediationAdException(ChartboostMediationError.LoadError.UnsupportedAdFormat))
            }
        }
    }

    /**
     * Attempt to load a Unity Ads banner.
     *
     * @param context The current [Context].
     * @param request An [PartnerAdLoadRequest] instance containing relevant data for the current ad load call.
     * @param listener A [PartnerAdListener] to notify Chartboost Mediation of ad events.
     */
    private suspend fun loadBannerAd(
        context: Context,
        request: PartnerAdLoadRequest,
        listener: PartnerAdListener,
    ): Result<PartnerAd> {
        if (context !is Activity) {
            PartnerLogController.log(LOAD_FAILED, "Context is not an Activity instance.")
            return Result.failure(ChartboostMediationAdException(ChartboostMediationError.LoadError.ActivityNotFound))
        }

        return suspendCancellableCoroutine { continuation ->
            fun resumeOnce(result: Result<PartnerAd>) {
                if (continuation.isActive) {
                    continuation.resume(result)
                }
            }

            val showListener =
                object : BannerShowListener {
                    override fun onImpression(banner: BannerAd) {
                        PartnerLogController.log(DID_TRACK_IMPRESSION)
                        listener.onPartnerAdImpression(
                            PartnerAd(
                                ad = banner.view,
                                details = emptyMap(),
                                request = request,
                            ),
                        )
                    }

                    override fun onClicked(banner: BannerAd) {
                        PartnerLogController.log(DID_CLICK)
                        listener.onPartnerAdClicked(
                            PartnerAd(
                                ad = banner.view,
                                details = emptyMap(),
                                request = request,
                            ),
                        )
                    }

                    override fun onFailedToShow(
                        banner: BannerAd,
                        error: UnityAdsError,
                    ) {
                        PartnerLogController.log(
                            CUSTOM,
                            "Banner failed to show. Error: ${error.code}. Message: ${error.message}",
                        )
                    }
                }

            val configuration =
                BannerConfiguration.Builder(
                    request.partnerPlacement,
                    getUnityAdsBannerSize(request.bannerSize?.asSize()),
                    showListener,
                ).withMediationInfo(mediationInfo)
                    .build()

            BannerAd.load(configuration) { banner, error ->
                if (banner != null && error == null) {
                    if (!continuation.isActive) return@load
                    readinessTracker[request.partnerPlacement] = true
                    bannerAds[request.identifier] = banner

                    PartnerLogController.log(LOAD_SUCCEEDED)
                    resumeOnce(
                        Result.success(
                            PartnerAd(
                                ad = banner.view,
                                details = emptyMap(),
                                request = request,
                            ),
                        ),
                    )
                } else {
                    readinessTracker[request.partnerPlacement] = false

                    PartnerLogController.log(
                        LOAD_FAILED,
                        "Error: ${error?.code}. Message: ${error?.message}",
                    )
                    resumeOnce(Result.failure(ChartboostMediationAdException(ChartboostMediationError.LoadError.Unknown)))
                }
            }
        }
    }

    /**
     * Attempt to load a Unity Ads fullscreen ad. This method supports both interstitial and rewarded ads.
     *
     * @param request An [PartnerAdLoadRequest] instance containing relevant data for the current ad load call.
     * @param listener A [PartnerAdListener] to notify Chartboost Mediation of ad events.
     */
    private suspend fun loadFullscreenAd(
        request: PartnerAdLoadRequest,
        listener: PartnerAdListener,
    ): Result<PartnerAd> {
        // Save the listener for later use.
        listeners[request.identifier] = listener

        val configuration =
            LoadConfiguration.Builder(request.partnerPlacement)
                .withMediationInfo(mediationInfo)
                .build()

        return suspendCancellableCoroutine { continuation ->
            if (request.format == PartnerAdFormats.REWARDED) {
                RewardedAd.load(configuration, FullscreenAdLoadListener(WeakReference(continuation), request))
            } else {
                InterstitialAd.load(configuration, FullscreenAdLoadListener(WeakReference(continuation), request))
            }
        }
    }

    /**
     * Attempt to show the currently loaded Unity Ads ad.
     *
     * @param activity The current [Activity]
     * @param partnerAd The [PartnerAd] object containing the ad to be shown.
     *
     * @return Result.success(PartnerAd) if the ad was successfully shown, Result.failure(Exception) otherwise.
     */
    override suspend fun show(
        activity: Activity,
        partnerAd: PartnerAd,
    ): Result<PartnerAd> {
        PartnerLogController.log(SHOW_STARTED)

        val listener = listeners.remove(partnerAd.request.identifier)

        return when (partnerAd.request.format) {
            // Banner ads do not have a separate "show" mechanism.
            PartnerAdFormats.BANNER -> {
                PartnerLogController.log(SHOW_SUCCEEDED)
                Result.success(partnerAd)
            }
            PartnerAdFormats.INTERSTITIAL, PartnerAdFormats.REWARDED ->
                showFullscreenAd(
                    activity,
                    partnerAd,
                    listener,
                )
            else -> {
                PartnerLogController.log(SHOW_FAILED)
                Result.failure(ChartboostMediationAdException(ChartboostMediationError.ShowError.UnsupportedAdFormat))
            }
        }
    }

    /**
     * Attempt to show a Unity Ads fullscreen ad.
     *
     * @param activity The current [Activity].
     * @param partnerAd The [PartnerAd] object containing the Unity Ads ad to be shown.
     * @param listener A [PartnerAdListener] to notify Chartboost Mediation of ad events.
     */
    private suspend fun showFullscreenAd(
        activity: Activity,
        partnerAd: PartnerAd,
        listener: PartnerAdListener?,
    ): Result<PartnerAd> {
        if (!readyToShow(partnerAd.request.partnerPlacement)) {
            return Result.failure(ChartboostMediationAdException(ChartboostMediationError.ShowError.InvalidPartnerPlacement))
        }

        readinessTracker[partnerAd.request.partnerPlacement] = false

        return suspendCancellableCoroutine { continuation ->
            val callbacks =
                FullscreenAdShowCallbacks(
                    WeakReference(continuation),
                    listener = listener,
                    partnerAd = partnerAd,
                )
            when (val ad = partnerAd.ad) {
                is RewardedAd -> ad.show(activity, null, callbacks.rewardedShowListener)
                is InterstitialAd -> ad.show(activity, null, callbacks.interstitialShowListener)
                else -> {
                    PartnerLogController.log(SHOW_FAILED, "Ad is not a Unity Ads fullscreen ad.")
                    callbacks.resumeOnce(
                        Result.failure(ChartboostMediationAdException(ChartboostMediationError.ShowError.AdNotFound)),
                    )
                }
            }
        }
    }

    /**
     * Check if the currently loaded Unity Ads ad is ready to be shown. This is only applicable to
     * fullscreen ads, as banner ads do not have a separate "show" mechanism.
     *
     * @param placement The Unity Ads placement associated with the current ad.
     *
     * @return True if the ad is ready to be shown, false otherwise.
     */
    private fun readyToShow(placement: String): Boolean {
        return when {
            readinessTracker[placement] != true -> {
                PartnerLogController.log(SHOW_FAILED, "Ad is not ready.")
                false
            }
            else -> true
        }
    }

    /**
     * Discard unnecessary Unity Ads ad objects and release resources.
     *
     * @param partnerAd The [PartnerAd] object containing the ad to be discarded.
     *
     * @return Result.success(PartnerAd) if the ad was successfully discarded, Result.failure(Exception) otherwise.
     */
    override suspend fun invalidate(partnerAd: PartnerAd): Result<PartnerAd> {
        PartnerLogController.log(INVALIDATE_STARTED)

        listeners.remove(partnerAd.request.identifier)
        readinessTracker.remove(partnerAd.request.partnerPlacement)

        // Unity Ads exposes no destroy API for ads; dropping our references is all that's possible.
        bannerAds.remove(partnerAd.request.identifier)

        PartnerLogController.log(INVALIDATE_SUCCEEDED)
        return Result.success(partnerAd)
    }

    override fun setConsents(
        context: Context,
        consents: Map<ConsentKey, ConsentValue>,
        modifiedKeys: Set<ConsentKey>,
    ) {
        val consent = consents[configuration.partnerId]?.takeIf { it.isNotBlank() }
            ?: consents[ConsentKeys.GDPR_CONSENT_GIVEN]?.takeIf { it.isNotBlank() }
        consent?.let {
            if (UnityAdsAdapterConfiguration.isGdprConsentOverridden) {
                return@let
            }
            if (it == ConsentValues.DOES_NOT_APPLY) {
                PartnerLogController.log(GDPR_NOT_APPLICABLE)
                return@let
            }

            PartnerLogController.log(
                when (it) {
                    ConsentValues.GRANTED -> GDPR_CONSENT_GRANTED
                    ConsentValues.DENIED -> GDPR_CONSENT_DENIED
                    else -> GDPR_CONSENT_UNKNOWN
                },
            )
            UnityAds.userConsent = it == ConsentValues.GRANTED
        }

        val hasGrantedUspConsent =
            consents[ConsentKeys.CCPA_OPT_IN]?.takeIf { it.isNotBlank() }
                ?.equals(ConsentValues.GRANTED)
                ?: consents[ConsentKeys.USP]?.takeIf { it.isNotBlank() }
                    ?.let { ConsentManagementPlatform.getUspConsentFromUspString(it) }
        hasGrantedUspConsent?.let {
            if (UnityAdsAdapterConfiguration.isPrivacyConsentOverridden) {
                return@let
            }
            PartnerLogController.log(
                if (hasGrantedUspConsent) {
                    USP_CONSENT_GRANTED
                } else {
                    USP_CONSENT_DENIED
                },
            )

            UnityAds.userOptOut = !hasGrantedUspConsent
        }
    }

    /**
     * Notify Unity Ads if the user is underage.
     *
     * @param context The current [Context].
     * @param isUserUnderage True if the user is underage, false otherwise.
     */
    override fun setIsUserUnderage(
        context: Context,
        isUserUnderage: Boolean,
    ) {
        PartnerLogController.log(
            if (isUserUnderage) {
                USER_IS_UNDERAGE
            } else {
                USER_IS_NOT_UNDERAGE
            },
        )

        // Underage users get non-behavioral (contextual) ads only.
        UnityAds.nonBehavioral = isUserUnderage
    }

    /**
     * Convert a Chartboost Mediation banner size into the corresponding Unity Ads banner size.
     *
     * @param size The Chartboost Mediation banner size.
     *
     * @return The Unity Ads banner size.
     */
    private fun getUnityAdsBannerSize(size: Size?): BannerSize {
        return size?.height?.let {
            when {
                it in 50 until 90 -> BannerSize.standard
                it in 90 until 250 -> BannerSize.leaderboard
                it >= 250 -> BannerSize(300, 250)
                else -> BannerSize.standard
            }
        } ?: BannerSize.standard
    }

    /**
     * Callback for loading fullscreen (interstitial and rewarded) ads.
     *
     * @param continuationRef A [WeakReference] to the [CancellableContinuation] to be resumed once the ad is loaded.
     * @param request A [PartnerAdLoadRequest] object containing the request.
     */
    private class FullscreenAdLoadListener<T : Any>(
        private val continuationRef: WeakReference<CancellableContinuation<Result<PartnerAd>>>,
        private val request: PartnerAdLoadRequest,
    ) : LoadListener<T> {
        fun resumeOnce(result: Result<PartnerAd>) {
            continuationRef.get()?.let {
                if (it.isActive) {
                    it.resume(result)
                }
            } ?: run {
                PartnerLogController.log(
                    LOAD_FAILED,
                    "Unable to resume continuation. Continuation is null."
                )
            }
        }

        override fun onAdLoaded(unityAd: T?, error: UnityAdsError?) {
            if (unityAd != null && error == null) {
                readinessTracker[request.partnerPlacement] = true

                PartnerLogController.log(LOAD_SUCCEEDED)
                resumeOnce(
                    Result.success(
                        PartnerAd(
                            ad = unityAd,
                            details = emptyMap(),
                            request = request,
                        ),
                    ),
                )
            } else {
                readinessTracker[request.partnerPlacement] = false

                PartnerLogController.log(LOAD_FAILED, "Error: ${error?.code}. Message: ${error?.message}")
                resumeOnce(Result.failure(ChartboostMediationAdException(getLoadError(error))))
            }
        }
    }

    /**
     * Callback for showing fullscreen (interstitial and rewarded) ads.
     *
     * @param continuationRef A [WeakReference] to the [CancellableContinuation] to be resumed once the ad is shown.
     * @param listener A [PartnerAdListener] to be notified of ad events.
     * @param partnerAd A [PartnerAd] object containing the ad to show.
     */
    private class FullscreenAdShowCallbacks(
        private val continuationRef: WeakReference<CancellableContinuation<Result<PartnerAd>>>,
        private val listener: PartnerAdListener?,
        private val partnerAd: PartnerAd,
    ) {
        fun resumeOnce(result: Result<PartnerAd>) {
            continuationRef.get()?.let {
                if (it.isActive) {
                    it.resume(result)
                }
            } ?: run {
                PartnerLogController.log(
                    SHOW_FAILED,
                    "Unable to resume continuation. Continuation is null."
                )
            }
        }

        private fun handleFailed(error: UnityAdsError) {
            PartnerLogController.log(
                SHOW_FAILED,
                "Error: ${error.code}. Message: ${error.message}",
            )
            resumeOnce(Result.failure(ChartboostMediationAdException(getShowError(error))))
        }

        private fun handleStarted() {
            PartnerLogController.log(SHOW_SUCCEEDED)
            listener?.onPartnerAdImpression(partnerAd)
                ?: PartnerLogController.log(
                    CUSTOM,
                    "Unable to fire onPartnerAdImpression for Unity Ads adapter.",
                )
            resumeOnce(Result.success(partnerAd))
        }

        private fun handleClicked() {
            PartnerLogController.log(DID_CLICK)
            listener?.onPartnerAdClicked(partnerAd) ?: run {
                PartnerLogController.log(
                    CUSTOM,
                    "Unable to fire onPartnerAdClicked for Unity Ads adapter. " +
                            "Listener is null.",
                )
            }
        }

        private fun handleCompleted() {
            readinessTracker[partnerAd.request.partnerPlacement] = false

            PartnerLogController.log(DID_DISMISS)
            listener?.onPartnerAdDismissed(partnerAd, null) ?: PartnerLogController.log(
                CUSTOM,
                "Unable to fire onPartnerAdClosed for Unity Ads adapter. " +
                        "Listener is null.",
            )
        }

        private fun handleRewarded() {
            PartnerLogController.log(DID_REWARD)
            listener?.onPartnerAdRewarded(partnerAd)
                ?: PartnerLogController.log(
                    CUSTOM,
                    "Unable to fire onPartnerAdRewarded for Unity Ads adapter. " +
                            "Listener is null.",
                )
        }

        val interstitialShowListener =
            object : InterstitialShowListener {
                override fun onFailed(unityAd: InterstitialAd, error: UnityAdsError) = handleFailed(error)

                override fun onStarted(unityAd: InterstitialAd) = handleStarted()

                override fun onClicked(unityAd: InterstitialAd) = handleClicked()

                override fun onCompleted(unityAd: InterstitialAd, state: ShowFinishState) = handleCompleted()
            }

        val rewardedShowListener =
            object : RewardedShowListener {
                override fun onFailed(unityAd: RewardedAd, error: UnityAdsError) = handleFailed(error)

                override fun onStarted(unityAd: RewardedAd) = handleStarted()

                override fun onClicked(unityAd: RewardedAd) = handleClicked()

                override fun onCompleted(unityAd: RewardedAd, state: ShowFinishState) = handleCompleted()

                override fun onRewarded(rewardedAd: RewardedAd) = handleRewarded()
            }
    }
}
