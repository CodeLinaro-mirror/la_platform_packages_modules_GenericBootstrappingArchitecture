package com.android.gbaservice.telephony;

import android.content.Context;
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
    public static final byte AKA_RESPONSE_SUCCESS   = (byte)0xDB;
    public static final byte AKA_RESPONSE_SYNC_FAIL = (byte)0xDC;
    private int mAppType = -1;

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
        String imei = mTelephonyManager.getImei(dataSlotId);
        GbaLog.d(TAG, "imei=" + imei);
        return imei;
    }

    public String getImpi(boolean isIsimOn) {
        String impi = mTelephonyManager.getIsimImpi();

        GbaLog.d(TAG, "getImpi :: slotId=" + mSlotId + ", impi=" + impi);

        if (!TextUtils.isEmpty(impi) && isIsimOn) {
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
        final String[] impu = mTelephonyManager.getIsimImpu();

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

    private boolean hasIsimInternal() {
        IGbaIsim isim = getIsimInterface();
        return (isim == null) ? false : isim.isIsimPresent();
    }

    private boolean isGbaSupportedInternal() {
        if (mTelephonyManager != null) {
            String ist = mTelephonyManager.getIsimIst();
            if (ist != null && ist.length() > 1 && (0x02 & (byte)ist.charAt(1)) != 0) {
                return true;
            }
        }

        return false;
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

    public void setAppType(int appType) {
        mAppType = appType;
    }

    public int getAppType() {
        GbaLog.d(TAG, "APP_TYPE: " + mAppType);
        return mAppType;
    }

    public String makeHex(byte[] bytes) {
        if (bytes == null) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public int parseHex(char ch) {
        if ('0' <= ch && ch <= '9') {
            return ch - '0';
        } else if ('a' <= ch && ch <= 'f') {
            return ch - 'a' + 10;
        } else if ('A' <= ch && ch <= 'F') {
            return ch - 'A' + 10;
        } else {
            throw new NumberFormatException("" + ch + " is not a valid hex digit");
        }
    }

    public byte[] parseHex(String hex) {
        if (hex == null) {
            return new byte[0];
        }

        if (hex.length() % 2 != 0) {
            throw new NumberFormatException(hex + " is not a valid hex string");
        }

        byte[] result = new byte[(hex.length()) / 2 + 1];
        result[0] = (byte)((hex.length()) / 2);
        for (int i = 0, j = 1; i < hex.length(); i += 2, j++) {
            int val = parseHex(hex.charAt(i)) * 16 + parseHex(hex.charAt(i + 1));
            byte b = (byte)(val & 0xFF);
            result[j] = b;
        }

        return result;
    }

    public byte[] concatHex(byte[] array1, byte[] array2) {
        int len = array1.length + array2.length;
        byte[] result = new byte[len];
        int index = 0;
        if (array1.length != 0) {
            for (byte b : array1) {
                result[index] = b;
                index++;
            }
        }

        if (array2.length != 0) {
            for (byte b : array2) {
                result[index] = b;
                index++;
            }
        }

        return result;
    }

    public byte[] subBytes(byte[] bytes, int beginIndex, int size) {
        if ((bytes == null) || (size < 0) || (bytes.length < beginIndex + size)) {
            GbaLog.e(TAG, "wrong parameter");
            return new byte[0];
        }

        byte[] ret = new byte[size];
        for (int i = 0; i < size; i++) {
            ret[i] = bytes[beginIndex + i];
        }

        return ret;
    }
}
