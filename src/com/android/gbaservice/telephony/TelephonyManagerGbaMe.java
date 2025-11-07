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
import android.telephony.TelephonyManager;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

/**
 * This class is used to perform the AKA calculation for GBA_ME authentication
 */
public class TelephonyManagerGbaMe extends TelephonyManagerGba {
    public static final String TAG = LogTag.getTag(TelephonyManagerGbaMe.class);

    public TelephonyManagerGbaMe(final Context context, int subId) {
        super(context, subId);
    }

    /**
     * It calculates AKA response based on rand and autn values
     *
     * @param rand RAND from nonce
     * @param autn AUTN from nonce
     * @return akaResponse
     */
    public AkaResponse calculateAkaResponse(final byte[] rand, final byte[] autn) {
        byte[] nonce = concatHex(parseHex(makeHex(rand)), parseHex(makeHex(autn)));
        String base64Nonce = android.util.Base64.encodeToString(
                nonce, android.util.Base64.NO_WRAP);
        String tmpResponse = mTelephonyManager.getIccAuthentication(getAppType(),
                TelephonyManager.AUTHTYPE_EAP_AKA, base64Nonce);

        GbaLog.e(TAG, "tmpResponse: " + tmpResponse);

        if (tmpResponse == null) {
            GbaLog.e(TAG, "Failed to get EAP-AKA response");
            return null;
        }

        byte[] eapAkaRes = android.util.Base64.decode(tmpResponse, android.util.Base64.DEFAULT);
        if (eapAkaRes == null) {
            GbaLog.e(TAG, "Base64 decode failed");
            return null;
        }

        AkaResponse akaResponse = null;
        if (eapAkaRes[0] == AKA_RESPONSE_SUCCESS) {
            int index = 1;
            if (eapAkaRes.length <= index) {
                return null;
            }

            int resLen = eapAkaRes[index];
            if (eapAkaRes.length < index + 1 + resLen) {
                return null;
            }

            byte[] res = subBytes(eapAkaRes, index + 1, resLen);
            index += 1 + resLen;

            if (eapAkaRes.length <= index) {
                return null;
            }
            int ckLen = eapAkaRes[index];
            if (eapAkaRes.length < index + 1 + ckLen) {
                return null;
            }

            byte[] ck = subBytes(eapAkaRes, index + 1, ckLen);
            index += 1 + ckLen;

            if (eapAkaRes.length <= index) {
                return null;
            }
            int ikLen = eapAkaRes[index];
            if (eapAkaRes.length < index + 1 + ikLen) {
                return null;
            }

            byte[] ik = subBytes(eapAkaRes, index + 1, ikLen);

            akaResponse = new AkaResponse(ck, ik, null, res, false);
        } else if (eapAkaRes[0] == AKA_RESPONSE_SYNC_FAIL) {
            // If SIM synchronization fails, the AUTS value is required for the
            // re-synchronization procedure. Ref TS 33.102 6.3.5
            int index = 1;
            int autsLen = eapAkaRes[index];

            if (autsLen != EXPECTED_AUTS_LENGTH) {
                GbaLog.d(
                        TAG,
                        "Synchronization failure: AUTS length must be "
                                + EXPECTED_AUTS_LENGTH
                                + ", but received "
                                + autsLen);
                return null;
            }

            byte[] auts = subBytes(eapAkaRes, index + 1, autsLen);

            akaResponse = new AkaResponse(null, null, auts, null, true);
        } else {
            GbaLog.e(TAG, "calculateAkaResponse # failed");
        }

        return akaResponse;
    }
}
