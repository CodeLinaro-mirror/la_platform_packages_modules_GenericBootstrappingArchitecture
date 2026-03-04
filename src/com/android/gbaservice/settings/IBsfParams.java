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
 * Interface for BSF settings
 */
public interface IBsfParams {

    /**
      * @return true=if Isim ON, or false
     */
    boolean isIsimOn();

    /**
     * @return schema used to perform authentication
     */
    String getSchema();

    /**
     * @return request URI
     */
    String getRequestUri();

    /**
     * @return host
     */
    String getHost();

    /**
     * @return PDN type
     */
    String getPdnType();

    /**
     * @return Rat policy
     */
    int getRatPolicy();

    /**
     * @return username
     */
    String getUsername();

    /**
     * @return realm value
     */
    String getRealm();

    /**
     * @return port value
     */
    int getPort();

    /**
     * @return BsfDns Name
     */
    String getBsfFullDnsName();

    /**
     * @return true=if host contains port num, or false
     */
    boolean getIsPortNumInHost();

    /**
     * @return App type
     */
    int getAppType();

    /**
     * @return Ximei Header
     */
    String getXimeiHeader();

    /**
     * @return HTTP Connection timeout
     */
    int getHttpConnectionTimeoutMs();

    /**
     * Used to set Isim status
     *
     * @param isIsimOn true/false
     */
    void setIsimOn(boolean isIsimOn);

    /**
     * Used to set schema
     *
     * @param schema http/https
     */
    void setSchema(String schema);

    /**
     * Used to set requested URI
     *
     * @param uri URI received from request
     */
    void setRequestUri(String uri);

    /**
     * Used to set host
     */
    void setHost(String host);

    /**
     * Used to set pdn type
     */
    void setPdnType(String pdnName);

    /**
     * Used to set RAT policy
     */
    void setRatPolicy(int ratPolicy);

    /**
     * Used to set userName
     */
    void setUserName(String userName);

    /**
     * Used to set Realm
     */
    void setRealm(String realm);

    /**
     * Used to set port value
     */
    void setPort(int port);

    /**
     * Used to set BsfDns name
     */
    void setBsfFullDnsName(String bsfFullDnsName);

    /**
     * Define whether host contains port number or not
     */
    void setIsPortNumInHost(boolean isPortNumInHost);

    /**
     * Used to set app type
     */
    void setAppType(int appType);

    /**
     * Used to set XimeiHeader
     */
    void setXimeiHeader(String ximeiHeader);

    /**
     * Used to set HttpConnectionTimeoutMs
     */
    void setHttpConnectionTimeoutMs(int httpConnectionTimeoutMs);
}
