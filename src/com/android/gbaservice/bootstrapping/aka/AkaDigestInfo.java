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
    final Qop mQOP;
    final Algorithm mALGORITHM;
    final Username mUSERNAME;
    final String mREALM;
    final String mPASSWORD;
    final Nonce mNONCE;
    final CNonce mCNONCE;
    final Nc mNC;
    final HttpMethod mMETHOD;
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
            String passw, Nonce nonce, CNonce cnonce, Nc nc, HttpMethod method,
            String digestUriValue, String entityBody) {
        super();
        this.mQOP = qop;
        this.mALGORITHM = algorithm;
        this.mUSERNAME = username;
        this.mREALM = realm;
        this.mPASSWORD = passw;
        this.mNONCE = nonce;
        this.mCNONCE = cnonce;
        this.mNC = nc;
        this.mMETHOD = method;
        this.mDigestUri = digestUriValue;
        this.mEntityBody = entityBody;
    }

    /**
     * @return qop AKA parameter
     */
    public Qop getQop() {
        return mQOP;
    }

    /**
     * @return algorithm AKA parameter
     */
    public Algorithm getAlgorithm() {
        return mALGORITHM;
    }

    /**
     * @return username AKA parameter
     */
    public Username getUsername() {
        return mUSERNAME;
    }

    /**
     * @return realm AKA parameter
     */
    public String getRealm() {
        return mREALM;
    }

    /**
     * @return passw AKA parameter
     */
    public String getPassw() {
        return mPASSWORD;
    }

    /**
     * @return nonce AKA parameter
     */
    public Nonce getNonce() {
        return mNONCE;
    }

    /**
     * @return cnonce AKA parameter
     */
    public CNonce getCnonce() {
        return mCNONCE;
    }

    /**
     * @return nc AKA parameter
     */
    public Nc getNc() {
        return mNC;
    }

    /**
     * @return HTTP method
     */
    public HttpMethod getMethod() {
        return mMETHOD;
    }

    /**
     * @return URI
     */
    public String getDigestUriValue() {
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
        sb.append("qop=").append(mQOP).append(", ");
        sb.append("algorithm=").append(mALGORITHM).append(", ");
        sb.append("realm=").append(mREALM).append(", ");
        sb.append("nonce=").append(mNONCE).append(", ");
        sb.append("cnonce=").append(mCNONCE).append(", ");
        sb.append("nc=").append(mNC).append(", ");
        sb.append("method=").append(mMETHOD).append(", ");
        sb.append("digestUriValue=").append(mDigestUri).append(", ");
        sb.append("entityBody=").append(mEntityBody).append("]");
        return sb.toString();
    }
}
