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

/*
 * Interface for BSF settings
 */
public interface IBsfParams {
    boolean isIsimOn();

    String getSchema();

    String getRequestUri();

    String getHost();

    String getPdnType();

    int getRatPolicy();

    String getUsername();

    String getRealm();

    int getPort();

    String getBsfFullDnsName();

    boolean getIsPortNumInHost();

    int getAppType();

    void setIsimOn(boolean isIsimOn);

    void setSchema(String schema);

    void setRequestUri(String uri);

    void setHost(String host);

    void setPdnType(String pdnName);

    void setRatPolicy(int ratPolicy);

    void setUserName(String userName);

    void setRealm(String realm);

    void setPort(int port);

    void setBsfFullDnsName(String bsfFullDnsName);

    void setIsPortNumInHost(boolean isPortNumInHost);

    void setAppType(int appType);
}
