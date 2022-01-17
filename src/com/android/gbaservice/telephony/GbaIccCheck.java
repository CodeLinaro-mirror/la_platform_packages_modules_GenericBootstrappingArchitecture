package com.android.gbaservice.telephony;

import com.android.gbaservice.GbaType;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

public class GbaIccCheck {
    private static final String TAG = LogTag.getTag(GbaIccCheck.class);
    private final TelephonyManagerGba mTelePhonyManagerGba;

    public GbaIccCheck(TelephonyManagerGba telephonyManagerGba){
        super();
        if (telephonyManagerGba == null) {
            throw new IllegalArgumentException("telephonyManagerGba is null!");
        }
        this.mTelePhonyManagerGba = telephonyManagerGba;
    }

    public GbaType getSupported() {
        GbaType result = GbaType.GBA_NONE;

        final boolean hasIccCard = mTelePhonyManagerGba.hasIccCard();
        GbaLog.d(TAG, "hasIccCard=" + hasIccCard);

        final boolean hasIsim = mTelePhonyManagerGba.hasIsim();
        GbaLog.d(TAG, "hasIsim=" + hasIsim);

        final boolean isGbaSupported = mTelePhonyManagerGba.isGbaSupported();
        GbaLog.d(TAG, "isGbaSupported=" + isGbaSupported);

        if (hasIccCard) {
            if (hasIsim) {
                if (mTelePhonyManagerGba.getImpi(true) == null) {
                    result = GbaType.GBA_NONE;
                } else if (isGbaSupported) {
                    result = GbaType.GBA_U;
                } else {
                    //result = GbaType.GBA_ME;
                    result = GbaType.GBA_NONE; //disable GBA_ME operations
                }
            }
        }

        GbaLog.d(TAG, "getSupported() result=" + result);
        return result;
    }
}
