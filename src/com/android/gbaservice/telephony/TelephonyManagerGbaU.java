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
import android.os.Bundle;
import android.telephony.TelephonyManager;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.util.Arrays;
import java.util.Base64;

/**
 * This class is used to calculate bootstrapping response and ksNaf key for GBA_U authentication
 */
public class TelephonyManagerGbaU extends TelephonyManagerGba {
    private static final String TAG = LogTag.getTag(TelephonyManagerGbaU.class);
    public static final String KEY_GBA_AUTS = "auts";
    public static final String KEY_GBA_RES = "res";

    public TelephonyManagerGbaU(final Context context, int subId) {
        super(context, subId);
    }

    /**
     * It is used to get RAND value stored in UICC
     */
    public String getRand() {
        // TODO: Will be modified after verifying the GBA_U change.
        /*final String rand = mTelephonyManager.getGbaBootstrappingParameters(getAppType()).get(0);
        GbaLog.d(TAG, "rand=" + rand);
        return rand;*/
        return "";
    }

    /**
     * It is used to get BTid value stored in UICC
     */
    public String getBtid() {
        // TODO: Will be modified after verifying the GBA_U change.
        /*final String btid = mTelephonyManager.getGbaBootstrappingParameters(getAppType()).get(1);
        GbaLog.d(TAG, "btid=" + btid);
        return btid;*/
        return "";
    }

    /**
     * It is used to get KeyLifeTimer stored in UICC
     * @return keyLifeTimer of the GBA Keys
     */
    public String getKeyLifeTime() {
        // TODO: Will be modified after verifying the GBA_U change.
        /*final String keyLifeTime =
                mTelephonyManager.getGbaBootstrappingParameters(getAppType()).get(2);
        GbaLog.d(TAG, "keyLifeTime=" + keyLifeTime);
        return keyLifeTime;*/
        return "";
    }

    /**
     * It is used to store rand, btid and keyLifeTimer values to the UICC
     *
     * @param rand RAND from nonce
     * @param btid transaction_ID calculated when GBA authentication is performed
     * @param keyLifetime indicates the lifetime for GBA Keys
     */
    public void setGbaBootstrappingParameters(final byte[] rand, final String btid,
            final String keyLifetime) {
        String randStr = Base64.getEncoder().encodeToString(rand);
        // TODO: Will be modified after UICC change is merged.
        /* boolean isSetGbaParameters =
        mTelephonyManager.setGbaBootstrappingParameters(getAppType(),
               randStr, btid, keyLifetime);
        GbaLog.d(TAG, "setGbaBootstrappingParameters: " + isSetGbaParameters);*/
        GbaLog.d(TAG, "rand=" + randStr);
        GbaLog.d(TAG, "btid=" + btid);
        GbaLog.d(TAG, "keyLifetime=" + keyLifetime);
    }

    /**
     * It calculates the GBA Bootstrapping response
     *
     * @param rand RAND from nonce
     * @param autn AUTN from nonce
     * @return GBA Bootstrapping response
     */
    public IAutsAndResProvider calculateGbaBootstrappingResponse(final byte[] rand,
            final byte[] autn) {
        GbaLog.i(TAG, "GbaBootstrap - starts");

        Bundle response = getGbaBootstrappingResponse(rand, autn);
        IAutsAndResProvider gbaBootstrappingResponse = null;

        if (response != null) {
            final byte[] auts = response.getByteArray(KEY_GBA_AUTS);
            final byte[] res = response.getByteArray(KEY_GBA_RES);
            gbaBootstrappingResponse = new GbaBootstrappingRespImpl(auts, res);
        } else {
            GbaLog.i(TAG, "Response is null");
        }

        GbaLog.i(TAG, "GbaBootstrap - ends");

        return gbaBootstrappingResponse;
    }

    /**
     * It calculates the NafKey
     *
     * @param nafId Network Application Function(NAF) ID
     * @return KsNaf key
     */
    public byte[] calculateNafExternalKey(final byte[] nafId) {
        GbaLog.i(TAG, "nafId " + Arrays.toString(nafId));
        final byte[] keyKsNaf = getNafExternalKey(nafId);
        return keyKsNaf;
    }

    private Bundle getGbaBootstrappingResponse(byte[] rand, byte[] autn) {
        GbaLog.d(TAG, "perform getIccAuthentication for Auth type: AUTHTYPE_GBA_BOOTSTRAP");
        byte[] nonce = concatHex(parseHex(makeHex(rand)), parseHex(makeHex(autn)));
        String base64Nonce = android.util.Base64.encodeToString(
                nonce, android.util.Base64.NO_WRAP);
        String tmpResponse = mTelephonyManager.getIccAuthentication(getAppType(),
                TelephonyManager.AUTHTYPE_GBA_BOOTSTRAP, base64Nonce);

        if (tmpResponse == null) {
            GbaLog.e(TAG, "Failed to get GBA_BOOTSTRAP response");
            return null;
        }

        byte[] gbaBootStrapResponse =
                android.util.Base64.decode(tmpResponse, android.util.Base64.DEFAULT);
        if (gbaBootStrapResponse.length <= 0) {
            GbaLog.e(TAG, "Base64 decode failed");
            return null;
        }

        Bundle response = new Bundle();

        if (gbaBootStrapResponse[0] == AKA_RESPONSE_SUCCESS) {
            int index = 1;
            if (gbaBootStrapResponse.length <= index) {
                return null;
            }

            int resLen = gbaBootStrapResponse[index];
            if (gbaBootStrapResponse.length < index + 1 + resLen) {
                return null;
            }

            byte[] res = subBytes(gbaBootStrapResponse, index + 1, resLen);
            response.putByteArray(KEY_GBA_RES, res);

        } else if (gbaBootStrapResponse[0] == AKA_RESPONSE_SYNC_FAIL) {
            // If SIM synchronization fails, the AUTS value is required for the
            // re-synchronization procedure. Ref TS 33.102 6.3.5
            int index = 1;

            int autsLen = gbaBootStrapResponse[index];
            if (autsLen != EXPECTED_AUTS_LENGTH) {
                GbaLog.d(
                        TAG,
                        "Synchronization failure: AUTS length must be "
                                + EXPECTED_AUTS_LENGTH
                                + ", but received "
                                + autsLen);
                return null;
            }

            byte[] auts = subBytes(gbaBootStrapResponse, index + 1, autsLen);
            response.putByteArray(KEY_GBA_AUTS, auts);
        } else {
            GbaLog.e(TAG, "calculateAkaResponse # failed");
        }

        return response;
    }

    private byte[] getNafExternalKey(byte[] nafId) {
        GbaLog.d(TAG, "perform getIccAuthentication for Auth type: AUTHTYPE_GBA_NAF_KEY_EXTERNAL");
        byte[] nonce = parseHex(makeHex(nafId));
        String base64Nonce =
                android.util.Base64.encodeToString(nonce, android.util.Base64.NO_WRAP);
        String tmpResponse = mTelephonyManager.getIccAuthentication(getAppType(),
                TelephonyManager.AUTHTYPE_GBA_NAF_KEY_EXTERNAL, base64Nonce);

        if (tmpResponse == null) {
            GbaLog.e(TAG, "Failed to get GBA_NAF_KEY_EXTERNAL response");
            return null;
        }

        byte[] nafKey = android.util.Base64.decode(tmpResponse, android.util.Base64.DEFAULT);
        if (nafKey == null) {
            GbaLog.e(TAG, "Base64 decode failed");
            return null;
        }

        byte[] nafKeyExternal = null;
        if (nafKey[0] == AKA_RESPONSE_SUCCESS) {
            int index = 1;
            int nafLen = nafKey[index];
            nafKeyExternal = subBytes(nafKey, index + 1, nafLen);
        } else {
            GbaLog.d(TAG, "getNafExternalKey # failed");
        }
        GbaLog.d(TAG, "getNafExternalKey KsNafExternal : " + Arrays.toString(nafKeyExternal));

        return nafKeyExternal;
    }
}
