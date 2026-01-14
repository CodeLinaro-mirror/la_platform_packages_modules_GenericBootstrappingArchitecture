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
 * This class returns detailed information parsed from the Authorization Header
 */
public class AuthHeader {
    // get challenge request fields
    private String mUserName;
    private String mRealm;
    private String mNonce;
    private String mUri;
    private String mResponse;

    // B-TID request additional fields
    private String mQop;
    private String mNc;
    private String mCNonce;
    private String mOpaque;
    private String mAlgorithm;

    // synchronization failure indicator, for challenge request
    private String mAuts;

    public AuthHeader(String username, String realm, String nonce, String uri,
            String response) {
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
        this.mCNonce = cnonce;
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

    public String getCNonce() {
        return mCNonce;
    }

    public void setCnonce(String cnonce) {
        this.mCNonce = cnonce;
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
                + ", nc=" + mNc + ", cnonce=" + mCNonce + ", opaque=" + mOpaque
                + ", algorithm=" + mAlgorithm + ", auts=" + mAuts + "]";
    }

}
