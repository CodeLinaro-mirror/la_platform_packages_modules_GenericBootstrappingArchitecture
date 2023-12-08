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

/**
 * This class returns the contents of the Authorization Header
 */
public class WwwAuthHeader {
    public static final String QOP_AUTH_INT = "auth-int";
    private String mType;
    private String mRealm;
    private String mNonce;
    private String mAlgorithm;
    private String mQop;
    private String mOpaque;
    private boolean mStale;

    public WwwAuthHeader() {
        super();
    }

    /**
     * @return realm AKA parameter
     */
    public String getRealm() {
        return mRealm;
    }

    /**
     * @param realm AKA parameter
     */
    public void setRealm(String realm) {
        this.mRealm = realm;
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

    /**
     * @return algorithm AKA parameter
     */
    public String getAlgorithm() {
        return mAlgorithm;
    }

    /**
     * @param algorithm AKA parameter
     */
    public void setAlgorithm(String algorithm) {
        this.mAlgorithm = algorithm;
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
     * @param algorithm AKA parameter
     */
    public void setAlgorithm(AlgoMd5 algorithm) {
        this.mAlgorithm = algorithm.stringValue();
    }

    /**
     *
     */
    public void setStale(boolean stale) {
        this.mStale = stale;
    }

    /**
     * @return type
     */
    public String getType() {
        return mType;
    }

    /**
     *
     */
    public void setType(String type) {
        this.mType = type;
    }

    @Override
    public String toString() {
        return "WwwAuthenticateHeader [realm=" + mRealm + ", type=" + mType + ", nonce=" + mNonce
                + ", algorithm=" + mAlgorithm + ", qop=" + mQop + ", opaque=" + mOpaque + ", stale="
                + mStale + "]";
    }
}
