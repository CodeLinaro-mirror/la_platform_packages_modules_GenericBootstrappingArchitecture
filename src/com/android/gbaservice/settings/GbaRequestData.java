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

package com.android.gbaservice.settings;

import android.net.Uri;

public class GbaRequestData {

    // Fill the data from the GBA request we receive from Applications

    protected int mSubscriptionId = -1;
    protected int mToken = -1;
    protected int mAppType = -1;
    protected byte[] mSecurityProtocol;
    protected boolean mForceBootStrapping = false;
    protected Uri mNafUrl = null;

    // Static loading materials ----------------------------------
    // Public methods --------------------------------------------
    public GbaRequestData(int subscriptionId, int token, int appType, Uri nafUrl,
            byte[] securityProtocol, boolean forceBootstrapping) {
        this.mSubscriptionId = subscriptionId;
        this.mToken = token;
        this.mAppType = appType;
        this.mNafUrl = nafUrl;
        this.mForceBootStrapping = forceBootstrapping;
        this.mSecurityProtocol = securityProtocol;
    }

    public int getSubscriptionId() {
        return mSubscriptionId;
    }

    public int getToken() {
        return mToken;
    }

    public Uri getNafUrl() {
        return mNafUrl;
    }

    public int getAppType() {
        return mAppType;
    }

    public boolean getForceBootstrapping() {
        return mForceBootStrapping;
    }

    public byte[] getSecurityProtocol() {
        return mSecurityProtocol;
    }

    public void setSubscriptionId(int subscriptionId) {
        mSubscriptionId = subscriptionId;
    }

    public void setToken(int token) {
        mToken = token;
    }

    public void setNafUrl( Uri nafUrl) {
        mNafUrl = nafUrl;
    }

    public void setAppType(int appType) {
        mAppType = appType;
    }

    public void setForceBootstrapping(boolean forceBootstrapping) {
        mForceBootStrapping = forceBootstrapping;
    }

    public void setSecurityProtocol (byte[] securityProtocol) {
        mSecurityProtocol = securityProtocol;
    }

}
