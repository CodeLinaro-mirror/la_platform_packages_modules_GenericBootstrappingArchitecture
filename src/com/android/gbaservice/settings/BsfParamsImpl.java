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

/**
 * Getter and Setter class to access various parameters related to authentication
 */
public class BsfParamsImpl implements IBsfParams {
    private String mRequestUri;
    private String mHost;
    private String mPdnName;
    private int mRatPolicy;
    private String mUserName;
    private String mRealm;
    private int mPort;
    private String mBsfFullDnsName;
    private String mSchema;
    private boolean mIsPortNumInHost;
    private boolean mIsIsim;
    private int mAppType;
    private String mXimeiHeader;
    private int mHttpConnectionTimeoutMs;

    public BsfParamsImpl() {
    }

    public boolean isIsimOn() {
        return mIsIsim;
    }

    public void setIsimOn(boolean isIsimOn) {
        mIsIsim = isIsimOn;
    }

    public String getSchema() {
        return mSchema;
    }

    public void setSchema(String schema) {
        mSchema = schema;
    }

    public String getRequestUri() {
        return mRequestUri;
    }

    public void setRequestUri(String uri) {
        mRequestUri = uri;
    }

    public String getHost() {
        return mHost;
    }

    public void setHost(String host) {
        mHost = host;
    }

    public String getPdnType() {
        return mPdnName;
    }

    public void setPdnType(String pdnName) {
        mPdnName = pdnName;
    }

    public int getRatPolicy() {
        return mRatPolicy;
    }

    public void setRatPolicy(int ratPolicy) {
        mRatPolicy = ratPolicy;
    }

    public String getUsername() {
        return mUserName;
    }

    public void setUserName(String userName) {
        mUserName = userName;
    }

    public String getRealm() {
        return mRealm;
    }

    public void setRealm(String realm) {
        mRealm = realm;
    }

    public int getPort() {
        return mPort;
    }

    public void setPort(int port) {
        mPort = port;
    }

    public String getBsfFullDnsName() {
        return mBsfFullDnsName;
    }

    public void setBsfFullDnsName(String bsfFullDnsName) {
        mBsfFullDnsName = bsfFullDnsName;
    }

    public boolean getIsPortNumInHost() {
        return mIsPortNumInHost;
    }

    public void setIsPortNumInHost(boolean isPortNumInHost) {
        mIsPortNumInHost = isPortNumInHost;
    }

    public int getAppType() {
        return mAppType;
    }

    public void setAppType(int appType) {
        mAppType = appType;
    }

    public String getXimeiHeader() {
        return mXimeiHeader;
    }

    public void setXimeiHeader(String ximeiHeader) {
        mXimeiHeader = ximeiHeader;
    }

    public int getHttpConnectionTimeoutMs() {
        return mHttpConnectionTimeoutMs;
    }

    public void setHttpConnectionTimeoutMs(int httpConnectionTimeoutMs) {
        mHttpConnectionTimeoutMs = httpConnectionTimeoutMs;
    }

    @Override
    public String toString() {
        return "BsfSettingsImpl [requestUri=" + mRequestUri + ", host=" + mHost + ", username="
                + mUserName + ", realm=" + mRealm + ", port=" + mPort + ", bsfFullDnsName="
                + mBsfFullDnsName + ", schema=" + mSchema + ", ximeiHeader=" + mXimeiHeader + "]";
    }
}
