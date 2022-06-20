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

package com.android.gbaservice.bootstrapping.bsfclient;

public class BsfRespResult {
    private final BsfResp mBSF_RESPONSE;
    private final String mOPAQUE;
    private final String mRESPONSE;

    public BsfRespResult(final BsfResp bsfResponse, final String opaque,
            final String response) {
        super();
        this.mBSF_RESPONSE = bsfResponse;
        this.mOPAQUE = opaque;
        this.mRESPONSE = response;
    }

    public BsfResp getBsfResponse() {
        return mBSF_RESPONSE;
    }

    public String getOpaque() {
        return mOPAQUE;
    }

    public String getResponse() {
        return mRESPONSE;
    }
}
