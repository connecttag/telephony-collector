package org.connecttag.services.telephony.collector

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
public data class SignalStrengthInfo(
    val gsmSignal: Int? = null,
    val cdmaSignal: Int? = null,
    val lteSignal: Int? = null,
)

@Keep
@Serializable
public data class SimCardDetails(
    val slotIndex: Int? = null,
    val subscriptionId: Int? = null,
    val displayName: String? = null,
    val carrierName: String? = null,
    val countryIso: String? = null,
    val mobileCountryCode: String? = null,
    val mobileNetworkCode: String? = null,
    val numberInSlot: String? = null,
    val simSerialNumber: String? = null,
    val imsi: String? = null,
    val imei: String? = null,
    val meid: String? = null,
    val networkType: String? = null,
    val networkOperatorName: String? = null,
    val networkOperator: String? = null,
    val simState: String? = null,
    val isRoaming: Boolean? = null,
    val phoneType: String? = null,
    val dataState: String? = null,
    val serviceProvider: String? = null,
    val signalStrength: SignalStrengthInfo? = null,
    val iccId: String? = null,
    val isEmbedded: Boolean? = null,
    val isOpportunistic: Boolean? = null,
    val hasCard: Boolean? = null,
    val isActive: Boolean? = null,
    val cardId: Int? = null,
    val isESim: Boolean? = null,
    val mobileDataEnabled: Boolean? = null,
)

@Keep
@Serializable
public data class SimCardsInfo(
    val isMultiSim: Boolean? = null,
    val simCount: Int? = null,
    val simCards: List<SimCardDetails>? = emptyList(),
)

public fun getPhoneTypeName(phoneType: Int): String {
    return when (phoneType) {
        0 -> "NONE"
        1 -> "GSM"
        2 -> "CDMA"
        3 -> "SIP"
        else -> "UNKNOWN"
    }
}

public fun getDataStateName(dataState: Int): String {
    return when (dataState) {
        0 -> "DISCONNECTED"
        1 -> "CONNECTING"
        2 -> "CONNECTED"
        3 -> "SUSPENDED"
        else -> "UNKNOWN"
    }
}
