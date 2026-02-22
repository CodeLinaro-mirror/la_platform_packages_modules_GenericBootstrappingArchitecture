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
 * This class provide the UserAgent information and version
 */
public class UaParamsImpl implements IUaParams {
    private final String mUserAgent;
    private final String mUserAgentVersion;

    public UaParamsImpl(final String userAgentName, final String userAgentVersion) {
        this.mUserAgent = userAgentName;
        this.mUserAgentVersion = userAgentVersion;
    }

    public String getUserAgentName() {
        return mUserAgent;
    }

    public String getUserAgentVersion() {
        return mUserAgentVersion;
    }

    @Override
    public String toString() {
        return "UserAgentSettingsImpl [userAgentName=" + mUserAgent + ", userAgentVersion="
                + mUserAgentVersion + "]";
    }
}
