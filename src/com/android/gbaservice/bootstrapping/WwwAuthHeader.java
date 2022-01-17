package com.android.gbaservice.bootstrapping;

public class WwwAuthHeader {
    public static final String QOP_AUTH = "auth";

    public static final String QOP_AUTH_INT = "auth-int";

    public final static String HEADER_NAME = "WWW-Authenticate";

    private String type;

    private String realm;

    private String nonce;

    private String algorithm;

    private String qop;

    private String opaque;

    private boolean stale;

    public WwwAuthHeader() {
        super();
    }

    /**
     * @param type AKA parameter
     * @param realm AKA parameter
     * @param nonce AKA parameter
     * @param algorithm AKA parameter
     * @param qop AKA parameter
     * @param opaque AKA parameter
     * @param stale AKA parameter
     */
    public WwwAuthHeader(String type, String realm, String nonce, String algorithm,
            String qop, String opaque, boolean stale) {
        super();
        this.type = type;
        this.realm = realm;
        this.nonce = nonce;
        this.algorithm = algorithm;
        this.qop = qop;
        this.opaque = opaque;
        this.stale = stale;
    }

    /**
     * @return realm AKA parameter
     */
    public String getRealm() {
        return realm;
    }

    /**
     * @param realm AKA parameter
     */
    public void setRealm(String realm) {
        this.realm = realm;
    }

    /**
     * @return nonce AKA parameter
     */
    public String getNonce() {
        return nonce;
    }

    /**
     * @param nonce AKA parameter
     */
    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    /**
     * @return algorithm AKA parameter
     */
    public String getAlgorithm() {
        return algorithm;
    }

    /**
     * @param algorithm AKA parameter
     */
    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    /**
     * @return qop AKA parameter
     */
    public String getQop() {
        return qop;
    }

    /**
     * @param qop AKA parameter
     */
    public void setQop(String qop) {
        this.qop = qop;
    }

    /**
     * @return opaque AKA parameter
     */
    public String getOpaque() {
        return opaque;
    }

    /**
     * @param opaque AKA parameter
     */
    public void setOpaque(String opaque) {
        this.opaque = opaque;
    }

    /**
     * @param algorithm AKA parameter
     */
    public void setAlgorithm(AlgoMd5 algorithm) {
        this.algorithm = algorithm.stringValue();
    }

    /**
     * @param stale
     */
    public void setStale(boolean stale) {
        this.stale = stale;
    }

    /**
     * @return type
     */
    public String getType() {
        return type;
    }

    /**
     * @param type
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * @return isStale
     */
    public boolean isStale() {
        return stale;
    }

    @Override
    public String toString() {
        return "WwwAuthenticateHeader [realm=" + realm + ", type=" + type + ", nonce=" + nonce
                + ", algorithm=" + algorithm + ", qop=" + qop + ", opaque=" + opaque + ", stale="
                + stale + "]";
    }
}
