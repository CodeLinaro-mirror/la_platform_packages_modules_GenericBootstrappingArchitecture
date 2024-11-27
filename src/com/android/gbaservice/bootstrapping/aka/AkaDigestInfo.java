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

package com.android.gbaservice.bootstrapping.aka;

import com.android.gbaservice.bootstrapping.wrappers.CNonce;
import com.android.gbaservice.bootstrapping.wrappers.Nc;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;

/** It is used to get the AKA parameters required to perform the AKA Digest calculation. */
public class AkaDigestInfo {
    final Qop mQop;
    final Algorithm mAlgorithm;
    final Username mUsername;
    final String mRealm;
    final String mPassword;
    final Nonce mNonce;
    final CNonce mCNonce;
    final Nc mNc;
    final HttpMethod mMethod;
    final String mDigestUri;
    final String mEntityBody;

    /**
     * @param qop AKA parameter
     * @param algorithm AKA parameter
     * @param username AKA parameter
     * @param realm AKA parameter
     * @param passw AKA parameter
     * @param nonce AKA parameter
     * @param cnonce AKA parameter
     * @param nc AKA parameter
     * @param method HTTP request type
     * @param digestUriValue URI
     * @param entityBody HTTP body
     */
    public AkaDigestInfo(Qop qop, Algorithm algorithm, Username username, String realm,
            String password, Nonce nonce, CNonce cnonce, Nc nc, HttpMethod method,
            String digestUri, String entityBody) {
        super();
        this.mQop = qop;
        this.mAlgorithm = algorithm;
        this.mUsername = username;
        this.mRealm = realm;
        this.mPassword = password;
        this.mNonce = nonce;
        this.mCNonce = cnonce;
        this.mNc = nc;
        this.mMethod = method;
        this.mDigestUri = digestUri;
        this.mEntityBody = entityBody;
    }

    /**
     * @return qop AKA parameter
     */
    public Qop getQop() {
        return mQop;
    }

    /**
     * @return algorithm AKA parameter
     */
    public Algorithm getAlgorithm() {
        return mAlgorithm;
    }

    /**
     * @return username AKA parameter
     */
    public Username getUsername() {
        return mUsername;
    }

    /**
     * @return realm AKA parameter
     */
    public String getRealm() {
        return mRealm;
    }

    /**
     * @return passw AKA parameter
     */
    public String getPassword() {
        return mPassword;
    }

    /**
     * @return nonce AKA parameter
     */
    public Nonce getNonce() {
        return mNonce;
    }

    /**
     * @return cnonce AKA parameter
     */
    public CNonce getCNonce() {
        return mCNonce;
    }

    /**
     * @return nc AKA parameter
     */
    public Nc getNc() {
        return mNc;
    }

    /**
     * @return HTTP method
     */
    public HttpMethod getMethod() {
        return mMethod;
    }

    /**
     * @return URI
     */
    public String getDigestUri() {
        return mDigestUri;
    }

    /**
     * @return HTTP entity body
     */
    public String getEntityBody() {
        return mEntityBody;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("AkaDigestInfo [");
        sb.append("qop=").append(mQop).append(", ");
        sb.append("algorithm=").append(mAlgorithm).append(", ");
        sb.append("realm=").append(mRealm).append(", ");
        sb.append("nonce=").append(mNonce).append(", ");
        sb.append("cnonce=").append(mCNonce).append(", ");
        sb.append("nc=").append(mNc).append(", ");
        sb.append("method=").append(mMethod).append(", ");
        sb.append("digestUri=").append(mDigestUri).append(", ");
        sb.append("entityBody=").append(mEntityBody).append("]");
        return sb.toString();
    }
}
