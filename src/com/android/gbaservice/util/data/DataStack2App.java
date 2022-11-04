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

package com.android.gbaservice.util.data;

/**
 * Getter and Setter methods to fill the data based on HTTP response
 */
public class DataStack2App {
    private int mStatusCode;
    private String mServer;
    private String mWWWAuthenticate;
    private String mWWWAuthInfo;
    private String mContentType;
    private String mParseXmlEntity;

    public int getStatusCode() {
        return mStatusCode;
    }

    public void setStatusCode(int mStatusCode) {
        this.mStatusCode = mStatusCode;
    }

    public String getServer() {
        return mServer;
    }

    public void setServer(String mServer) {
        this.mServer = mServer;
    }

    public String getWWWAuthenticate() {
        return mWWWAuthenticate;
    }

    public void setWWWAuthenticate(String mWWWAuthenticate) {
        this.mWWWAuthenticate = mWWWAuthenticate;
    }

    public String getWWWAuthInfo() {
        return mWWWAuthInfo;
    }

    public void setWWWAuthInfo(String mWWWAuthInfo) {
        this.mWWWAuthInfo = mWWWAuthInfo;
    }

    public String getContentType() {
        return mContentType;
    }

    public void setContentType(String mContentType) {
        this.mContentType = mContentType;
    }

    public String getParseXmlEntity() {
        return mParseXmlEntity;
    }

    public void setParseXmlEntity(String mParseXmlEntity) {
        this.mParseXmlEntity = mParseXmlEntity;
    }
}
