package com.android.gbaservice.bootstrapping;

public class AuthHeader {
    public final static String HEADER_NAME = "Authorization";

    // get challenge request fields
    private String mUserName;
    private String mRealm;        // AKA parameter
    private String mNonce;        // AKA parameter
    private String mUri;            // AKA parameter
    private String mResponse;    // AKA parameter

    // B-TID request additional fields
    private String mQop;            // AKA parameter
    private String mNc;            // AKA parameter
    private String mCnonce;        // AKA parameter
    private String mOpaque;        // AKA parameter
    private String mAlgorithm;    // AKA parameter

    // synchronization failure indicator, for challenge request
    private String mAuts;

    public AuthHeader() {
        super();
    }

    public AuthHeader(String username, String realm, String nonce, String uri,
            String response) {
        super();
        this.mUserName = username;
        this.mRealm = realm;
        this.mNonce = nonce;
        this.mUri = uri;
        this.mResponse = response;
    }

    public AuthHeader(String username, String realm, String nonce, String uri,
            String response, String qop, String nc, String cnonce, String opaque, String algorithm,
            String auts) {
        super();
        this.mUserName = username;
        this.mRealm = realm;
        this.mNonce = nonce;
        this.mUri = uri;
        this.mResponse = response;
        this.mQop = qop;
        this.mNc = nc;
        this.mCnonce = cnonce;
        this.mOpaque = opaque;
        this.mAlgorithm = algorithm;
        this.mAuts = auts;
    }

    public String getUsername() {
        return mUserName;
    }

    public void setUsername(String username) {
        this.mUserName = username;
    }

    public String getRealm() {
        return mRealm;
    }

    public void setRealm(String realm) {
        this.mRealm = realm;
    }

    public String getNonce() {
        return mNonce;
    }

    public void setNonce(String nonce) {
        this.mNonce = nonce;
    }

    public String getUri() {
        return mUri;
    }

    public void setUri(String uri) {
        this.mUri = uri;
    }

    public String getResponse() {
        return mResponse;
    }

    public void setResponse(String response) {
        this.mResponse = response;
    }

    public String getQop() {
        return mQop;
    }

    public void setQop(String qop) {
        this.mQop = qop;
    }

    public String getNc() {
        return mNc;
    }

    public void setNc(String nc) {
        this.mNc = nc;
    }

    public String getCnonce() {
        return mCnonce;
    }

    public void setCnonce(String cnonce) {
        this.mCnonce = cnonce;
    }

    public String getOpaque() {
        return mOpaque;
    }

    public void setOpaque(String opaque) {
        this.mOpaque = opaque;
    }

    public String getAlgorithm() {
        return mAlgorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.mAlgorithm = algorithm;
    }

    public String getAuts() {
        return mAuts;
    }

    public void setAuts(String auts) {
        this.mAuts = auts;
    }

    @Override
    public String toString() {
        return "AuthorizationHeader [username=" + mUserName + ", realm=" + mRealm + ", nonce="
                + mNonce + ", uri=" + mUri + ", response=" + mResponse + ", qop=" + mQop
                + ", nc=" + mNc + ", cnonce=" + mCnonce + ", opaque=" + mOpaque
                + ", algorithm=" + mAlgorithm + ", auts=" + mAuts + "]";
    }

}
