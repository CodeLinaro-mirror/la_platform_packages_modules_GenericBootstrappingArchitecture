package com.android.gbaservice.telephony;

import android.content.Context;
import android.os.Bundle;
import android.telephony.TelephonyManager;

import com.android.gbaservice.IGbaIsim;
import com.android.gbaservice.bootstrapping.wrappers.Auts;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.FastHex;

import java.util.Base64;

public class TelephonyManagerGbaU extends TelephonyManagerGba {
    private static final String TAG = LogTag.getTag(TelephonyManagerGbaU.class);

    public static final String KEY_GBA_AUTS = "auts";

    public static final String KEY_GBA_RES = "res";

    public TelephonyManagerGbaU(final Context context, int slotID) {
        super(context, slotID);
    }

    public String getRand() {
        // TODO: Will be modified after verifying the GBA_U change.
        /*final String rand = mTelephonyManager.getGbaBootstrappingParameters(getAppType()).get(0);
        GbaLog.d(TAG, "rand=" + rand);
        return rand;*/
        return "";
    }

    public String getBtid() {
        // TODO: Will be modified after verifying the GBA_U change.
        /*final String btid = mTelephonyManager.getGbaBootstrappingParameters(getAppType()).get(1);
        GbaLog.d(TAG, "btid=" + btid);
        return btid;*/
        return "";
    }

    public String getKeyLifeTime() {
        // TODO: Will be modified after verifying the GBA_U change.
        /*final String keyLifeTime =
                mTelephonyManager.getGbaBootstrappingParameters(getAppType()).get(2);
        GbaLog.d(TAG, "keyLifeTime=" + keyLifeTime);
        return keyLifeTime;*/
        return "";
    }

    public void setGbaBootstrappingParameters(final byte[] rand, final String btid,
            final String keyLifetime) {
        String randStr = Base64.getEncoder().encodeToString(rand);
        boolean isSetGbaParameters = mTelephonyManager.setGbaBootstrappingParameters(getAppType(),
                randStr, btid, keyLifetime);
        GbaLog.d(TAG, "setGbaBootstrappingParameters: " + isSetGbaParameters);
        GbaLog.d(TAG, "rand=" + randStr);
        GbaLog.d(TAG, "btid=" + btid);
        GbaLog.d(TAG, "keyLifetime=" + keyLifetime);
    }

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
            final byte[] DUMMY_AUTS = new byte[] {
                    101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112
            };
            final byte[] DUMMY_RES = null;

            final Auts dummyAuts = new Auts(DUMMY_AUTS);

            final byte[] auts = dummyAuts.getAutsBin();

            gbaBootstrappingResponse = new GbaBootstrappingRespImpl(auts, DUMMY_RES);
        }

        GbaLog.i(TAG, "GbaBootstrap - ends");

        return gbaBootstrappingResponse;
    }

    public byte[] calculateNafExternalKey(final byte[] nafId) {
        GbaLog.i(TAG, "nafId " + nafId.toString());
        final byte[] keyKsNaf = getNafExternalKey(nafId);

        if(keyKsNaf != null) {
            for(byte b : keyKsNaf) {
                GbaLog.d(TAG, "ksNaf=" + b);
            }
        }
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
        if (gbaBootStrapResponse == null) {
            GbaLog.e(TAG, "Base64 decode failed");
            return null;
        }

        Bundle response = new Bundle();

        if (gbaBootStrapResponse[0] == AKA_RESPONSE_SUCCESS) {
            int index = 1;
            int resLen = gbaBootStrapResponse[index];
            byte[] res = subBytes(gbaBootStrapResponse, index + 1, resLen);
           response.putByteArray(KEY_GBA_RES, res);

        } else if (gbaBootStrapResponse[0] == AKA_RESPONSE_SYNC_FAIL) {
            GbaLog.d(TAG, "calculateAkaResponse # Synchronization required");
            int tmpLen = gbaBootStrapResponse[1];
            byte[] auts = subBytes(gbaBootStrapResponse, 2, tmpLen);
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
        GbaLog.d(TAG, "getNafExternalKey KsNafExternal : " + nafKeyExternal);

        return nafKeyExternal;
    }
}
