package com.android.gbaservice.bootstrapping;

public class AuthInfoHeader {

    private String mQop;
    private String mRspAuth;
    private String mCNonce;
    private String mNonceCount;
    private String mOpaque;
    private String mNonce;

    public AuthInfoHeader() {
        super();
    }

    /**
     * @param qop AKA parameter
     * @param rspauth AKA parameter
     * @param cnonce AKA parameter
     * @param nonceCount AKA parameter
     * @param opaque AKA parameter
     * @param nonce AKA parameter
     */
    public AuthInfoHeader(String qop, String rspauth, String cnonce, String nonceCount,
            String opaque, String nonce) {
        super();
        this.mQop = qop;
        this.mRspAuth = rspauth;
        this.mCNonce = cnonce;
        this.mNonceCount = nonceCount;
        this.mOpaque = opaque;
        this.mNonce = nonce;
    }

    /**
     * @return qop AKA parameter
     */
    public String getQop() {
        return mQop;
    }

    /**
     * @param qop AKA parameter
     */
    public void setQop(String qop) {
        this.mQop = qop;
    }

    /**
     * @return rspauth AKA parameter
     */
    public String getRspauth() {
        return mRspAuth;
    }

    /**
     * @param rspauth AKA parameter
     */
    public void setRspauth(String rspauth) {
        this.mRspAuth = rspauth;
    }

    /**
     * @return cnonce AKA parameter
     */
    public String getCnonce() {
        return mCNonce;
    }

    /**
     * @param cnonce AKA parameter
     */
    public void setCnonce(String cnonce) {
        this.mCNonce = cnonce;
    }

    /**
     * @return nc AKA parameter
     */
    public String getNonceCount() {
        return mNonceCount;
    }

    /**
     * @param nc AKA parameter
     */
    public void setNonceCount(String nc) {
        this.mNonceCount = nc;
    }

    /**
     * @return opaque AKA parameter
     */
    public String getOpaque() {
        return mOpaque;
    }

    /**
     * @param opaque AKA parameter
     */
    public void setOpaque(String opaque) {
        this.mOpaque = opaque;
    }

    /**
     * @return nonce AKA parameter
     */
    public String getNonce() {
        return mNonce;
    }

    /**
     * @param nonce AKA parameter
     */
    public void setNonce(String nonce) {
        this.mNonce = nonce;
    }

    @Override
    public String toString() {
        return "AuthenticationInfoHeader [qop=" + mQop + ", rspauth=" + mRspAuth + ", cnonce="
                + mCNonce + ", nonceCount=" + mNonceCount + ", opaque=" + mOpaque
                + ", nonce=" + mNonce + "]";
    }
}
