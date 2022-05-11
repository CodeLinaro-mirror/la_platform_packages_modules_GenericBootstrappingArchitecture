package com.android.gbaservice.telephony;

import android.content.Context;
import android.telephony.TelephonyManager;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;
import com.android.internal.telephony.PhoneConstants;
import com.android.internal.util.HexDump;

public class TelephonyManagerGbaMe extends TelephonyManagerGba {
    public static final String TAG = LogTag.getTag(TelephonyManagerGbaMe.class);

    public TelephonyManagerGbaMe(final Context context, int slotID) {
        super(context, slotID);
    }

    public AkaResponse calculateAkaResponse(final byte[] rand, final byte[] autn) {
        byte[] nonce = concatHex(parseHex(makeHex(rand)), parseHex(makeHex(autn)));
        String base64Nonce = android.util.Base64.encodeToString(
                nonce, android.util.Base64.NO_WRAP);
        String tmpResponse = mTelephonyManager.getIccAuthentication(getAppType(),
                TelephonyManager.AUTHTYPE_EAP_AKA, base64Nonce);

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
            int resLen = eapAkaRes[index];
            byte[] res = subBytes(eapAkaRes, index + 1, resLen);

            index += 1 + resLen;
            int ckLen = eapAkaRes[index];
            byte[] ck = subBytes(eapAkaRes, index + 1, ckLen);

            index += 1 + ckLen;
            int ikLen = eapAkaRes[index];
            byte[] ik = subBytes(eapAkaRes, index + 1, ikLen);

            akaResponse = new AkaResponse(ck, ik, null, res, false);
        } else if (eapAkaRes[0] == AKA_RESPONSE_SYNC_FAIL) {
            GbaLog.d(TAG, "calculateAkaResponse # Synchronization required");

            int tmpLen = eapAkaRes[1];
            byte[] auts = subBytes(eapAkaRes, 2, tmpLen);

            akaResponse = new AkaResponse(null, null, auts, null, true);
        } else {
            GbaLog.e(TAG, "calculateAkaResponse # failed");
        }

        return akaResponse;
    }
}
