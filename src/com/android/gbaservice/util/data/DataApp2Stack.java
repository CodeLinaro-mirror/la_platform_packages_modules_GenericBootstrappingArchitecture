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
 * Getter and Setter methods to fill the data while performing HTTP requests
 */
public class DataApp2Stack {
    private String mUri;
    private String mHost;
    private String mUserAgent;
    private String mDate;
    private String mAccept;
    private String mXimei;
    private String mAuthorization;
    private int mHttpConnectionTimeoutMs;

    public String getUri() {
        return mUri;
    }

    public String getHost() {
        return mHost;
    }

    public String getUserAgent() {
        return mUserAgent;
    }

    public String getDate() {
        return mDate;
    }

    public String getAccept() {
        return mAccept;
    }

    public String getXimei() {
        return mXimei;
    }

    public String getAuthorization() {
        return mAuthorization;
    }

    public int getHttpConnectionTimeoutMs() {
        return mHttpConnectionTimeoutMs;
    }

    public void setUri(String mUri) {
        this.mUri = mUri;
    }

    public void setHost(String mHost) {
        this.mHost = mHost;
    }

    public void setUserAgent(String mUserAgent) {
        this.mUserAgent = mUserAgent;
    }

    public void setDate(String mDate) {
        this.mDate = mDate;
    }

    public void setAccept(String mAccept) {
        this.mAccept = mAccept;
    }

    public void setXimei(String ximei) {
        this.mXimei = ximei;
    }

    public void setAuthorization(String mAuthorization) {
        this.mAuthorization = mAuthorization;
    }

    public void setHttpConnectionTimeoutMs(int httpConnectionTimeoutMs) {
        this.mHttpConnectionTimeoutMs = httpConnectionTimeoutMs;
    }
}
