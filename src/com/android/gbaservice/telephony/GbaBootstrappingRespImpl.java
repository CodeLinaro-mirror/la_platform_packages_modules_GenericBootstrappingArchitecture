package com.android.gbaservice.telephony;

import java.util.Arrays;

class GbaBootstrappingRespImpl implements IAutsAndResProvider {
    private final byte[] mAUTS;

    private final byte[] mRES;

    /**
     * @param auts - AKA synchronization failure marker
     * @param res - RES
     */
    public GbaBootstrappingRespImpl(final byte[] auts, final byte[] res) {
       // super();
        this.mAUTS = auts;
        this.mRES = res;
    }

    public byte[] getRes() {
        return mRES;
    }

    public byte[] getAuts() {
        return mAUTS;
    }

    @Override
    public String toString() {
        return "GbaBootstrappingRespImpl [auts=" + Arrays.toString(mAUTS) +
                ", res=" + Arrays.toString(mRES) + "]";
    }

}
