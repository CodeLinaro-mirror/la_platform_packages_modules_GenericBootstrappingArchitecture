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

package com.android.gbaservice.bootstrapping;

public class WwwAuthHeader {
    public static final String QOP_AUTH_INT = "auth-int";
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
     *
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
     *
     */
    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "WwwAuthenticateHeader [realm=" + realm + ", type=" + type + ", nonce=" + nonce
                + ", algorithm=" + algorithm + ", qop=" + qop + ", opaque=" + opaque + ", stale="
                + stale + "]";
    }
}
