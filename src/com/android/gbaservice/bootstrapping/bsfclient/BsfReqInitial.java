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

import com.android.gbaservice.bootstrapping.AuthHeader;
import com.android.gbaservice.bootstrapping.AuthHeaderFormatter;
import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.settings.IBsfParams;
import com.android.gbaservice.settings.IUaParams;
import com.android.gbaservice.util.data.DataApp2Stack;

class BsfReqInitial extends BsfReq {
    private static final String INITIAL_NONCE_VALUE = "";
    private static final String INITIAL_RESPONSE_VALUE = "";

    public BsfReqInitial(final IBsfParams bsfParams, final Username username,
            final IUaParams uaParams, final GbaType gbaTypeIndicator, final String imei) {
        super(bsfParams, username, uaParams, gbaTypeIndicator, imei);
    }

    protected void buildCustom(DataApp2Stack datasource) {
        final String nonce = INITIAL_NONCE_VALUE;
        final String response = INITIAL_RESPONSE_VALUE;
        final String uri = mBsfParams.getRequestUri();
        final String realm = mBsfParams.getRealm();

        AuthHeader authHeader = new AuthHeader(mUserName.getValue(), realm, nonce, uri, response);

        AuthHeaderFormatter authHeaderFormatter = new AuthHeaderFormatter(authHeader);

        String headerValue = authHeaderFormatter.getHeaderValue();

        datasource.setAuthorization(headerValue);
    }
}
