package com.android.gbaservice.telephony;

import android.content.Context;
import android.telephony.TelephonyManager;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;
import com.android.internal.telephony.PhoneConstants;
import com.android.internal.util.HexDump;

public class TelephonyManagerGbaMe extends TelephonyManagerGba {
    public static final String TAG = LogTag.getTag(TelephonyManagerGbaMe.class);
    private static final byte AKA_RESPONSE_SUCCESS   = (byte)0xDB;
    private static final byte AKA_RESPONSE_SYNC_FAIL = (byte)0xDC;

    public TelephonyManagerGbaMe(final Context context, int slotID) {
        super(context, slotID);
    }

    public AkaResponse calculateAkaResponse(final byte[] rand, final byte[] autn) {
        byte[] nonce = concatHex(parseHex(makeHex(rand)), parseHex(makeHex(autn)));
        String base64Nonce = android.util.Base64.encodeToString(
                nonce, android.util.Base64.NO_WRAP);
        String tmpResponse = mTelephonyManager.getIccAuthentication(TelephonyManager.APPTYPE_USIM,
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

    private String makeHex(byte[] bytes) {
        if (bytes == null) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private int parseHex(char ch) {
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

    private byte[] parseHex(String hex) {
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

    private byte[] concatHex(byte[] array1, byte[] array2) {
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

    private byte[] subBytes(byte[] bytes, int beginIndex, int size) {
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
