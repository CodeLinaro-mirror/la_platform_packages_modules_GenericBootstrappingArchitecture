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

/**
 * This class returns the BSF response after the GBA authentication transaction is completed
 */
public class BsfRespResult {
    private final BsfResp mBsfResponse;
    private final String mOpaque;
    private final String mResponse;

    public BsfRespResult(final BsfResp bsfResponse, final String opaque,
            final String response) {
        super();
        this.mBsfResponse = bsfResponse;
        this.mOpaque = opaque;
        this.mResponse = response;
    }

    public BsfResp getBsfResponse() {
        return mBsfResponse;
    }

    public String getOpaque() {
        return mOpaque;
    }

    public String getResponse() {
        return mResponse;
    }
}
