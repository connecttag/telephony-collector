package org.connecttag.services.telephony.collector

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.CellSignalStrengthLte
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.content.ContextCompat

public class TelephonyCollectorImpl(
    private val context: Context,
) : ITelephonyCollector {

    private companion object {
        private const val TAG = "TelephonyCollector"
    }

    @SuppressLint("MissingPermission")
    override fun collectSimCardsInfo(): CollectionResult<SimCardsInfo> {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)) {
            return CollectionResult.Unsupported
        }

        if (!hasReadPhoneStatePermission()) {
            return CollectionResult.PermissionDenied(
                permissions = listOf(Manifest.permission.READ_PHONE_STATE),
                feature = "telephony",
            )
        }

        val telephonyManager =
            context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
                ?: return CollectionResult.Unsupported

        val subscriptionManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
        } else {
            null
        }

        return runCatching<CollectionResult<SimCardsInfo>> {
            CollectionResult.Available(
                SimCardsInfo(
                    isMultiSim = telephonyManager.phoneCount > 1,
                    simCount = telephonyManager.phoneCount,
                    simCards = getSimCardsDetails(telephonyManager, subscriptionManager),
                )
            )
        }.getOrElse { error ->
            Log.e(TAG, "Error collecting SIM cards info", error)
            CollectionResult.Error(error)
        }
    }

    private fun hasReadPhoneStatePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    private fun getSimCardsDetails(
        telephonyManager: TelephonyManager,
        subscriptionManager: SubscriptionManager?,
    ): List<SimCardDetails> {
        val subscriptionInfoList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            subscriptionManager?.activeSubscriptionInfoList.orEmpty()
        } else {
            emptyList()
        }

        return if (subscriptionInfoList.isEmpty()) {
            (0 until telephonyManager.phoneCount).map { slotIndex ->
                SimCardDetails(
                    slotIndex = slotIndex,
                    carrierName = telephonyManager.simOperatorName.orEmpty(),
                    networkOperatorName = telephonyManager.networkOperatorName.orEmpty(),
                    networkOperator = telephonyManager.networkOperator.orEmpty(),
                    countryIso = telephonyManager.simCountryIso.orEmpty(),
                    mobileCountryCode = telephonyManager.simOperator?.take(3).orEmpty(),
                    mobileNetworkCode = telephonyManager.simOperator?.drop(3).orEmpty(),
                    hasCard = isSimInserted(telephonyManager, slotIndex),
                    isESim = isESimSlot(subscriptionManager, slotIndex),
                    isActive = isSlotActive(subscriptionManager, slotIndex),
                )
            }
        } else {
            subscriptionInfoList.mapNotNull { subscriptionInfo ->
                getSimCardDetails(telephonyManager, subscriptionInfo)
            }
        }
    }

    private fun getSimCardDetails(
        telephonyManager: TelephonyManager,
        subscriptionInfo: SubscriptionInfo,
    ): SimCardDetails? {
        return runCatching {
            val simSlotIndex = subscriptionInfo.simSlotIndex
            val perSimTelephonyManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                telephonyManager.createForSubscriptionId(subscriptionInfo.subscriptionId)
            } else {
                telephonyManager
            }

            SimCardDetails(
                slotIndex = simSlotIndex,
                subscriptionId = subscriptionInfo.subscriptionId,
                displayName = subscriptionInfo.displayName?.toString().orEmpty(),
                carrierName = subscriptionInfo.carrierName?.toString().orEmpty(),
                countryIso = subscriptionInfo.countryIso.orEmpty(),
                mobileCountryCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    subscriptionInfo.mccString.orEmpty()
                } else {
                    subscriptionInfo.mcc.toString()
                },
                mobileNetworkCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    subscriptionInfo.mncString.orEmpty()
                } else {
                    subscriptionInfo.mnc.toString()
                },
                networkType = getNetworkTypeName(perSimTelephonyManager.networkType),
                simState = getSimStateName(perSimTelephonyManager.simState),
                isRoaming = perSimTelephonyManager.isNetworkRoaming,
                phoneType = getPhoneTypeName(perSimTelephonyManager.phoneType),
                dataState = getDataStateName(perSimTelephonyManager.dataState),
                serviceProvider = perSimTelephonyManager.simOperatorName.orEmpty(),
                signalStrength = getSignalStrength(perSimTelephonyManager),
                isEmbedded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    subscriptionInfo.isEmbedded
                } else {
                    false
                },
                isOpportunistic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    subscriptionInfo.isOpportunistic
                } else {
                    false
                },
                cardId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    subscriptionInfo.cardId
                } else {
                    -1
                },
                isActive = true,
                mobileDataEnabled = null,
            )
        }.onFailure { error ->
            Log.e(TAG, "Error creating SimCardDetails", error)
        }.getOrNull()
    }

    private fun isSimInserted(telephonyManager: TelephonyManager, slotIndex: Int): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            telephonyManager.getSimState(slotIndex) != TelephonyManager.SIM_STATE_ABSENT
        } else {
            slotIndex == 0 && telephonyManager.simState != TelephonyManager.SIM_STATE_ABSENT
        }
    }

    @SuppressLint("MissingPermission")
    private fun isSlotActive(subscriptionManager: SubscriptionManager?, slotIndex: Int): Boolean {
        return if (subscriptionManager != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            subscriptionManager.activeSubscriptionInfoList.orEmpty().any { it.simSlotIndex == slotIndex }
        } else {
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun isESimSlot(subscriptionManager: SubscriptionManager?, slotIndex: Int): Boolean {
        return if (subscriptionManager != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            subscriptionManager.activeSubscriptionInfoList.orEmpty()
                .firstOrNull { it.simSlotIndex == slotIndex }
                ?.isEmbedded ?: false
        } else {
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun getSignalStrength(telephonyManager: TelephonyManager): SignalStrengthInfo? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null

        return runCatching {
            val signalStrength = telephonyManager.signalStrength ?: return@runCatching null
            val lteSignal = signalStrength.getCellSignalStrengths(CellSignalStrengthLte::class.java)
                .firstOrNull()
                ?.dbm

            SignalStrengthInfo(
                gsmSignal = signalStrength.gsmSignalStrength,
                cdmaSignal = signalStrength.cdmaDbm,
                lteSignal = lteSignal,
            )
        }.getOrNull()
    }

    private fun getNetworkTypeName(networkType: Int): String = when (networkType) {
        TelephonyManager.NETWORK_TYPE_GPRS -> "GPRS"
        TelephonyManager.NETWORK_TYPE_EDGE -> "EDGE"
        TelephonyManager.NETWORK_TYPE_UMTS -> "UMTS"
        TelephonyManager.NETWORK_TYPE_LTE -> "LTE"
        TelephonyManager.NETWORK_TYPE_NR -> "5G_NR"
        else -> "UNKNOWN"
    }

    private fun getSimStateName(simState: Int): String = when (simState) {
        TelephonyManager.SIM_STATE_ABSENT -> "ABSENT"
        TelephonyManager.SIM_STATE_READY -> "READY"
        TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN_REQUIRED"
        TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK_REQUIRED"
        TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "NETWORK_LOCKED"
        else -> "UNKNOWN"
    }
}
