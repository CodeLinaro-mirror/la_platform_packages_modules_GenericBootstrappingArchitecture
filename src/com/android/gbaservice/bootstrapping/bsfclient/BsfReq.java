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

import android.text.TextUtils;

import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.settings.IBsfParams;
import com.android.gbaservice.settings.IUaParams;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.data.DataApp2Stack;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.TimeZone;

abstract class BsfReq {
    private static final String TAG = LogTag.getTag(BsfReq.class);
    private static final String TMPI_INDICATOR = "3gpp-gba-tmpi";
    private static final String USER_AGENT_HEADER_SEPARATOR = "; ";
    private static final String ACCEPT_HEADER_VALUE = "*/*";

    protected final IBsfParams mBsfParams;
    protected final Username mUserName;
    private final IUaParams mUserAgentParams;
    private final GbaType mGbaType;
    private final String mImei;

    BsfReq(final IBsfParams bsfParams, final Username username, final IUaParams uaParams,
            final GbaType gbaTypeIndicator, final String imei) {
        super();
        this.mBsfParams = bsfParams;
        this.mUserName = username;
        this.mUserAgentParams = uaParams;
        this.mGbaType = gbaTypeIndicator;
        this.mImei = imei;
    }

    public DataApp2Stack build() {

        DataApp2Stack datasource = new DataApp2Stack();

        String uri = mBsfParams.getSchema() + "://" + mBsfParams.getBsfFullDnsName()
                + ":" + mBsfParams.getPort() + mBsfParams.getRequestUri();
        datasource.setUri(uri);

        buildHost(datasource);
        buildUserAgent(datasource);
        buildDate(datasource);
        buildAccept(datasource);

        if (TextUtils.isEmpty(mBsfParams.getXimeiHeader())) {
            datasource.setXimei(null);
        } else {
            buildXimei(datasource);
        }
        datasource.setHttpConnectionTimeoutMs(mBsfParams.getHttpConnectionTimeoutMs());
        buildCustom(datasource);
        return datasource;
    }

    protected void buildHost(DataApp2Stack datasource) {
        String headerValue = mBsfParams.getBsfFullDnsName();
        if (mBsfParams.getIsPortNumInHost()) {
            headerValue += ":" + mBsfParams.getPort();
        }

        GbaLog.d(TAG, "Host headerValue: " + headerValue);
        datasource.setHost(headerValue);
    }

    protected void buildXimei(DataApp2Stack datasource) {
        datasource.setXimei(mImei);
    }

    protected void buildDate(DataApp2Stack datasource) {
        final SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        String dateTimeString = sdf.format(System.currentTimeMillis());

        datasource.setDate(dateTimeString);
    }

    protected void buildUserAgent(DataApp2Stack datasource) {

        String userAgentHeaderNewValue = mUserAgentParams.getUserAgentName()
                + USER_AGENT_HEADER_SEPARATOR + mUserAgentParams.getUserAgentVersion()
                + USER_AGENT_HEADER_SEPARATOR + TMPI_INDICATOR;

        datasource.setUserAgent(userAgentHeaderNewValue);
    }

    /**
     * Adding Accept header
     */
    protected void buildAccept(DataApp2Stack datasource) {
        datasource.setAccept(ACCEPT_HEADER_VALUE);
    }

    protected abstract void buildCustom(DataApp2Stack datasource);
}
