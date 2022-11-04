/*
 * Copyright (C) 2021 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.gbaservice.telephony;

import android.content.Context;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.util.Arrays;

/**
 * Parent class for TelephonyManagerGbaMe and TelephonyManagerGbaU
 * This class helps in performing AKA and bootstrapping calculations
 * Also provides certain info such as IMPI, IMEI and NetworkOperator
 */
public class TelephonyManagerGba {
    private static final String TAG = LogTag.getTag(TelephonyManagerGba.class);
    protected final TelephonyManager mTelephonyManager;
    protected Context mContext = null;
    private int mSlotId = -1;
    public static final int INVALID_SUB_ID = SubscriptionManager.INVALID_SUBSCRIPTION_ID;
    public static final byte AKA_RESPONSE_SUCCESS = (byte) 0xDB;
    public static final byte AKA_RESPONSE_SYNC_FAIL = (byte) 0xDC;
    private int mAppType = -1;

    public TelephonyManagerGba(final Context context, int subId) {
        super();

        this.mContext = context;
        this.mSlotId = SubscriptionManager.getSlotIndex(subId);
        GbaLog.d(TAG, "TelephonyManagerGba =" + mSlotId);

        this.mTelephonyManager =
                mContext.getSystemService(TelephonyManager.class).createForSubscriptionId(subId);
    }

    /**
     * It returns the IMEI value for the respective SlotId
     *
     * @return IMEI value
     */
    public String getImei() {
        String imei = mTelephonyManager.getImei(mSlotId);
        GbaLog.d(TAG, "imei=" + imei);
        return imei;
    }

    /**
     * It returns the IMPI value from TelephonyManager
     *
     * @return IMPI value
     */
    public String getImpi(boolean isIsimOn) {
        String impi = mTelephonyManager.getIsimImpi();

        if (!TextUtils.isEmpty(impi) && isIsimOn) {
            return impi;
        }

        String mccmnc = mTelephonyManager.getSimOperator();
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

    /**
     * It returns the current Network operator from TelephonyManager
     *
     * @return current Network Operator
     */
    public String getNetworkOperator() {
        final String networkOperator = mTelephonyManager.getNetworkOperator();
        GbaLog.d(TAG, "networkOperator = telephonyManager.getNetworkOperator() "
                + networkOperator);
        return networkOperator;
    }

    /**
     * It specifies whether GBA is supported or not
     *
     * @return true=if gba supported, or false
     */
    public boolean isGbaSupported() {
        if (mTelephonyManager != null) {
            String ist = mTelephonyManager.getIsimIst();
            if (ist != null && ist.length() > 1 && (0x02 & (byte) ist.charAt(1)) != 0) {
                GbaLog.d(TAG, "isGbaSupported = telephonyManager.isGbaSupported(): TRUE");
                return true;
            }
        }

        GbaLog.d(TAG, "isGbaSupported = telephonyManager.isGbaSupported(): FALSE");
        return false;
    }

    /**
     * It returns the Subscription_Id for the respective SlotId
     *
     * @return the ICC card value
     */
    public int getSubId() {
        SubscriptionManager sm = mContext.getSystemService(SubscriptionManager.class);

        int[] subIds = sm.getSubscriptionIds(mSlotId);
        GbaLog.d(TAG, "change getSubId : " + Arrays.toString(subIds));
        if ((subIds != null) && (subIds.length > 0)) {
            GbaLog.d(TAG, "change getSubId for slot: " + subIds[0]);
            return subIds[0];
        }
        return INVALID_SUB_ID;
    }

    /**
     * It is used to set the app type
     *
     * @param appType Icc application type
     */
    public void setAppType(int appType) {
        mAppType = appType;
    }

    /**
     * It returns the current ICC application type
     * @return icc application type
     */
    public int getAppType() {
        GbaLog.d(TAG, "APP_TYPE: " + mAppType);
        return mAppType;
    }

    /**
     * @param bytes byte array
     * @return hex representation of the byte array
     */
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

    /**
     * @param ch input character
     * @return hex representation of the input character
     */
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

    /**
     * @param hex input hex string
     * @return byte array
     */
    public byte[] parseHex(String hex) {
        if (hex == null) {
            return new byte[0];
        }

        if (hex.length() % 2 != 0) {
            throw new NumberFormatException(hex + " is not a valid hex string");
        }

        byte[] result = new byte[(hex.length()) / 2 + 1];
        result[0] = (byte) ((hex.length()) / 2);
        for (int i = 0, j = 1; i < hex.length(); i += 2, j++) {
            int val = parseHex(hex.charAt(i)) * 16 + parseHex(hex.charAt(i + 1));
            byte b = (byte) (val & 0xFF);
            result[j] = b;
        }

        return result;
    }

    /**
     * @param array1 input byte array 1
     * @param array2 input byte array 2
     * @return concatenated byte array of array1 and array2
     */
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

    /**
     * @param bytes byte array
     * @param beginIndex starting index
     * @param size size of the byte array
     * @return subset byte array of input bytes
     */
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
