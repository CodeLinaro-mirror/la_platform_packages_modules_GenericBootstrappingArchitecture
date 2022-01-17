package com.android.gbaservice.telephony;

import android.content.Context;
import android.os.SystemProperties;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.sysprop.TelephonyProperties;

import com.android.gbaservice.GbaGlobal;
import com.android.gbaservice.IGbaIsim;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.util.List;

public class TelephonyManagerGba {
    private static final String TAG = LogTag.getTag(TelephonyManagerGba.class);
    protected final TelephonyManager mTelephonyManager;
    protected Context mContext = null;
    private int mSlotId = -1;
    public static final int INVALID_SUB_ID = SubscriptionManager.INVALID_SUBSCRIPTION_ID;

    public TelephonyManagerGba(final Context context, int slotID) {
        super();

        this.mContext = context;
        this.mSlotId = slotID;
        GbaLog.d(TAG, "TelephonyManagerGba =" + mSlotId);

        this.mTelephonyManager = mContext.getSystemService(TelephonyManager.class).
                createForSubscriptionId(getSubId());
    }

    public String getImei() {
        GbaLog.d(TAG, "getImei =" + mSlotId);
        int dataSlotId = getSlotId();
        GbaLog.d(TAG, "defDataSlotId = getDefaultSlotId for Data =" + dataSlotId);
        final String imei = mTelephonyManager.getImei(dataSlotId);
        GbaLog.d(TAG, "imei=" + imei);
        return imei;
    }

    public final String getImpi(boolean isIsimOn) {
        String impi = getImpiInternal();

        GbaLog.d(TAG, "getImpi :: slotId=" + mSlotId + ", impi=" + impi);

        if (!TextUtils.isEmpty(impi) && isIsimOn ) {
            return impi;
        }

        String mccmnc = getSimOperator();
        String imsi = mTelephonyManager.getSubscriberId();
        GbaLog.d(TAG, "iccOperatorNumeric=" + mccmnc);

        if (!TextUtils.isEmpty(mccmnc) && mccmnc.length() >= 5) {
            String mcc = mccmnc.substring(0, 3);
            String mnc = mccmnc.substring(3);

            if (mnc.length() == 2) {
                mnc = "0" + mnc;
            }

            impi = imsi + "@ims.mnc" + mnc + ".mcc" + mcc + ".3gppnetwork.org";
        }

        GbaLog.d(TAG, "GEN-IMPI=" + impi);

        return impi;
    }

    public String[] getImpu() {
        final String[] impu = getImpuInternal();

        if(impu != null) {
            for(String s : impu) {
                GbaLog.d(TAG, "String[] impu = telephonyManager.getIsimImpu() " + s);
            }
        }
        GbaLog.d(TAG, Thread.currentThread().getStackTrace()[2].getFileName() + "   " +
                Thread.currentThread().getStackTrace()[2].getMethodName() + "   " +
                Thread.currentThread().getStackTrace()[2].getLineNumber() + "   ");

        return impu;
    }

    public String getNetworkCountryIso() {
        final String networkCountryIso = mTelephonyManager.getNetworkCountryIso();
        GbaLog.d(TAG, "networkCountryIso = telephonyManager.getNetworkCountryIso() " +
                networkCountryIso);
        return networkCountryIso;
    }

    public String getNetworkOperator() {
        final String networkOperator = mTelephonyManager.getNetworkOperator();
        GbaLog.d(TAG, "networkOperator = telephonyManager.getNetworkOperator() " +
                networkOperator);
        return networkOperator;
    }

    public boolean hasIccCard() {
        final boolean res = mTelephonyManager.hasIccCard();
        GbaLog.d(TAG, "res = telephonyManager.hasIccCard() " + res);
        return res;
    }

    public boolean hasIsim() {
        final boolean hasIsim = hasIsimInternal();
        GbaLog.d(TAG, "hasIsim = telephonyManager.hasIsim() " + hasIsim);
        return hasIsim;

    }

    public boolean isGbaSupported() {
        final boolean isGbaSupported = isGbaSupportedInternal();
        GbaLog.d(TAG, "isGbaSupported = telephonyManager.isGbaSupported() " + isGbaSupported);
        return isGbaSupported;
    }

    public int getSlotId() {
        if (GbaGlobal.isMultiImsEnabled()) {
            int subId = getSubId();
            GbaLog.d(TAG, " default subId" + subId);
            return SubscriptionManager.getSlotIndex(subId);
        } else {
            int subId = SubscriptionManager.getDefaultDataSubscriptionId();
            GbaLog.d(TAG, " default subId" + subId);
            return SubscriptionManager.getSlotIndex(subId);
        }
    }


    public int getSubId() {
        SubscriptionManager sm = mContext.getSystemService(SubscriptionManager.class);

        int[] subIds = sm.getSubscriptionIds(mSlotId);
        GbaLog.d(TAG, "change getsubid : " + subIds);
        if ((subIds != null) && (subIds.length > 0)) {
            GbaLog.d(TAG, "change getsubid for slot: " + subIds[0]);
            return subIds[0];
        }
        return INVALID_SUB_ID;
    }

    protected IGbaIsim getIsimInterface() {
        return GbaGlobal.getIsimInterface(mSlotId);
    }

    private String getImpiInternal() {
        IGbaIsim isim = getIsimInterface();
        return (isim != null) ? isim.getImpi() : null;
    }

    private String[] getImpuInternal() {
        IGbaIsim isim = getIsimInterface();
        return (isim != null) ? isim.getImpu() : null;
    }

    private boolean hasIsimInternal() {
        IGbaIsim isim = getIsimInterface();
        return (isim == null) ? false : isim.isIsimPresent();
    }

    private boolean isGbaSupportedInternal() {
        IGbaIsim isim = getIsimInterface();
        return (isim == null) ? false : isim.isGbaSupported();
    }

    private String getSimOperator() {
        List<String> simOpList = TelephonyProperties.icc_operator_numeric();

        if (simOpList == null) {
            return "";
        } else if (mSlotId >= 0 && mSlotId < simOpList.size()) {
            return simOpList.get(mSlotId);
        }

        return "";
    }
}
