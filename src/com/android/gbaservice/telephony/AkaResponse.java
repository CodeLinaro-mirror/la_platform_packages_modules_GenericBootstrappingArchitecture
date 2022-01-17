package com.android.gbaservice.telephony;

public class AkaResponse implements IAutsAndResProvider {
    private final byte[] mCK;
    private final byte[] mIK;
    private final byte[] mAUTS;
    private final byte[] mRES;
    private boolean mbNeedAutsOnly;
    public AkaResponse(final byte[] ck, final byte[] ik,
            final byte[] auts, final byte[] res, final boolean bAuts) {
        super();
        this.mCK = ck;
        this.mIK = ik;
        this.mAUTS = auts;
        this.mRES = res;
        this.mbNeedAutsOnly = bAuts;
    }

    public byte[] getCk() {
        return mCK;
    }

    public byte[] getIk() {
        return mIK;
    }

    public byte[] getAuts() {
        return mAUTS;
    }

    public byte[] getRes() {
        return mRES;
    }

    public boolean getAutsOnly() {
        return mbNeedAutsOnly;
    }
}
