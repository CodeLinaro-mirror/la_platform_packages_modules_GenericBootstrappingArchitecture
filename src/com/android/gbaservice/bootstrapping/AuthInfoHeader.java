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
public class AuthInfoHeader {
    private String mQop;
    private String mRspAuth;
    private String mCNonce;
    private String mNonceCount;
    private String mOpaque;
    private String mNonce;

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
