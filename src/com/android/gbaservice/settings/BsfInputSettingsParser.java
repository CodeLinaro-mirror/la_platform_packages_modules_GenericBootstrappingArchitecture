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

import android.content.Context;
import android.telephony.TelephonyManager;

import com.android.gbaservice.GbaCarrierConfigManager;

/**
 * It is used to store the GBA parameters which are required to perform the GBA authentication
 * If parameters are null or not specified, default value of the parameters will be considered
 * for performing the authentication
 */
public class BsfInputSettingsParser {
    private final String mGbaType;

    public BsfInputSettingsParser(String strGbaType) {
        mGbaType = strGbaType;
    }

    /**
     * It is used to store the GBA parameters such as requestUri, port, PDN, Schema, UserAgent etc.
     *
     * @param context application context
     * @param subId the ICC card to be used for the bootstrapping authentication
     * @param appType icc application type
     * @param gbaCarrierConfigManager instance of GbaCarrierConfigManager
     * @return settingsProvider with parameters
     */
    public SettingsProviderImpl parseAndFillGbaParams(Context context, int subId, int appType,
            GbaCarrierConfigManager gbaCarrierConfigManager) {
        SettingsDefaultValueProvider nullPsFiller =
                new SettingsDefaultValueProvider(this.mGbaType, gbaCarrierConfigManager);

        String bsfFullDnsName = CarrierConfigProvider.getBsfFqdn(context, subId);
        if (bsfFullDnsName == null || bsfFullDnsName.isEmpty()) {
            bsfFullDnsName = nullPsFiller.generateBsfFullDnsName(context, appType, subId);
        }

        String requestUri = nullPsFiller.getDefaultReqUri();

        int iPort = CarrierConfigProvider.getBsfPort(context, subId);

        String strPdnType = "mobile_xcap";

        String schema = CarrierConfigProvider.bsfTransportType(context, subId);

        String userAgent = nullPsFiller.getDefaultUserAgentName();

        String ximeiHeader = gbaCarrierConfigManager.getXimeiHeader();

        boolean isIncludePortInBsfHeader = gbaCarrierConfigManager.isIncludePortInHostHeader();

        boolean isIsimOn = (appType == TelephonyManager.APPTYPE_ISIM) ? true : false;

        int httpConnectionTimeoutMs = gbaCarrierConfigManager.getHttpConnectionTimeoutMs();

        /*
         Parameters are filled as per Carrier Configuration
         Default values are filled if not defined in carrier configuration
         RatPolicy is currently set to default value i.e., 0
         RatPolicy will be removed as part of refactoring once QNS implements
         Host, realm values are set as null. if null, calculated during Bootstrapping
         isIsimOn and portNumInHost are hardcoded for now.
        */
        // TODO: Need to refactor, how the parameters are handled.
        SettingsProviderImpl spi = getSettingsProviderImpl(bsfFullDnsName, requestUri, iPort,
                        strPdnType, 0, null, null, schema, userAgent, isIsimOn,
                        isIncludePortInBsfHeader, appType, ximeiHeader, httpConnectionTimeoutMs);

        return spi;
    }

    private SettingsProviderImpl getSettingsProviderImpl(String bsfFullDnsName,
            String requestUri, int iPort, String pdnType, int ratPolicy,
            String host, String realm, String schema, String userAgent, boolean isIsimOn,
            boolean includePortInBsfHeader, int appType, String ximeiHeader,
            int httpConnectionTimeoutMs) {
        IBsfParams bsfCoreDetails = new BsfParamsImpl();
        bsfCoreDetails.setBsfFullDnsName(bsfFullDnsName);
        bsfCoreDetails.setRequestUri(requestUri);
        bsfCoreDetails.setPort(iPort);
        bsfCoreDetails.setHost(host);
        bsfCoreDetails.setRealm(realm);
        bsfCoreDetails.setSchema(schema);
        bsfCoreDetails.setUserName(null);  //will be filled latter using telephony support
        bsfCoreDetails.setPdnType(pdnType);
        bsfCoreDetails.setRatPolicy(ratPolicy);
        bsfCoreDetails.setIsimOn(isIsimOn);
        bsfCoreDetails.setIsPortNumInHost(includePortInBsfHeader);
        bsfCoreDetails.setAppType(appType);
        bsfCoreDetails.setXimeiHeader(ximeiHeader);
        bsfCoreDetails.setHttpConnectionTimeoutMs(httpConnectionTimeoutMs);

        IUaParams userAgentDetails = new UaParamsImpl(userAgent, "Release 1");

        SettingsProviderImpl spi = new SettingsProviderImpl(bsfCoreDetails, userAgentDetails);
        return spi;
    }
}
