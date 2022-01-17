package com.android.gbaservice.telephony;

import android.content.Context;
import android.os.Bundle;
import android.telephony.TelephonyManager;

import com.android.gbaservice.IGbaIsim;
import com.android.gbaservice.bootstrapping.wrappers.Auts;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import java.util.concurrent.atomic.AtomicReference;

public class TelephonyManagerGbaU extends TelephonyManagerGba {

    private static final String TAG = LogTag.getTag(TelephonyManagerGbaU.class);

    public TelephonyManagerGbaU(final Context context, int slotID) {
        super(context, slotID);
    }

    public byte[] getRand() {
        final byte[] rand = getRandInternal();
        if(rand != null) {
            for(byte b : rand) {
                GbaLog.d(TAG, "rand=" + b);
            }
        }
        return rand;
    }

    public String getBtid() {
        final String btid = getBTidInternal();
        GbaLog.d(TAG, "btid=" + btid);
        return btid;
    }

    public String getKeyLifeTime() {
        final String keyLifeTime = getKeyLifetimeInternal();
        GbaLog.d(TAG, "keyLifeTime=" + keyLifeTime);
        return keyLifeTime;
    }

    public void setGbaBootstrappingParameters(final byte[] rand, final String btid,
            final String keyLifetime) {
        setGbaBootstrappingParametersInternal(rand, btid, keyLifetime);
        for(byte b : rand) {
            GbaLog.d(TAG, "rand=" + b);
        }
        GbaLog.d(TAG, "btid=" + btid);
        GbaLog.d(TAG, "keyLifetime=" + keyLifetime);
    }

    //ToDo- to be modified
    public IAutsAndResProvider calculateGbaBootstrappingResponse(final byte[] rand,
        final byte[] autn) {
        GbaLog.i(TAG, "GbaBootstrap - starts");

        Bundle response = getGbaBootstrappingResponse(rand, autn);
        IAutsAndResProvider gbaBootstrappingResponse = null;

    //ToDo - replace bootstrap response
        if (response != null) {
            final byte[] auts = response.getByteArray(IGbaIsim.KEY_GBA_AUTS);
            final byte[] res = response.getByteArray(IGbaIsim.KEY_GBA_RES);

            gbaBootstrappingResponse = new GbaBootstrappingRespImpl(auts, res);
        } else {    // For testing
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

    private byte[] getRandInternal() {
        IGbaIsim isim = getIsimInterface();
        return (isim != null) ? isim.getRand() : null;
    }

    private String getBTidInternal() {
        IGbaIsim isim = getIsimInterface();
        return (isim != null) ? isim.getBTid() : null;
    }

    private String getKeyLifetimeInternal() {
        IGbaIsim isim = getIsimInterface();
        return (isim != null) ? isim.getKeyLifetime() : null;
    }

    private void setGbaBootstrappingParametersInternal(
            byte[] rand, String btid, String keyLifetime) {
        IGbaIsim isim = getIsimInterface();

        if (isim != null) {
            isim.setGbaBootstrappingParameters(rand, btid, keyLifetime);
        }
    }

    private Bundle getGbaBootstrappingResponse(byte[] rand, byte[] autn) {
        IGbaIsim isim = getIsimInterface();
        return (isim != null) ? isim.getGbaBootstrappingResponse(rand, autn) : null;
    }

    private byte[] getNafExternalKey(byte[] nafId) {
        IGbaIsim isim = getIsimInterface();
        return (isim != null) ? isim.getNafExternalKey(nafId) : null;
    }
}
