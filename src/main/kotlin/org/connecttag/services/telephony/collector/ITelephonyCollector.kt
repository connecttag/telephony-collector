package org.connecttag.services.telephony.collector

public interface ITelephonyCollector {
    public fun collectSimCardsInfo(): CollectionResult<SimCardsInfo>

    public fun collectSimCardsInfoOrEmpty(): SimCardsInfo {
        return collectSimCardsInfo().getOrNull() ?: SimCardsInfo(
            isMultiSim = false,
            simCount = 0,
            simCards = emptyList(),
        )
    }
}
