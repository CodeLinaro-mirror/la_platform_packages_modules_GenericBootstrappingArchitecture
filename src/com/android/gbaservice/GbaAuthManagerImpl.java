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

package com.android.gbaservice;

import android.content.Context;

import com.android.gbaservice.settings.BsfInputSettingsParser;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.telephony.TelephonyManagerGba;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.telephony.TelephonyManagerGbaU;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.util.Arrays;

/**
 * This class initiates the GBA Authentication process. Currently, only GBA_ME & GBA_U
 * authentication types have been handled. Once the authentication is done, the result is then
 * forwarded to the DefaultGbaService
 */
public class GbaAuthManagerImpl {
    private static final String TAG = LogTag.getTag(GbaAuthManagerImpl.class);
    private final Context mAndroidContext;

    public GbaAuthManagerImpl(final Context androidContext) {
        this.mAndroidContext = androidContext;
    }

    protected GbaNetworkTask getGbaNetworkTask(String nafFqdn, byte[] nafSecureProtocolId,
            int subId, int appType, String gbaType) {
        TelephonyManagerGba telephonyManagerGba;
        BsfInputSettingsParser parsBsfObj;

        GbaCarrierConfigManager gbaConfigManager = new GbaCarrierConfigManager(subId,
                mAndroidContext);

        if (gbaType.equalsIgnoreCase("3GPP-bootstrapping")) {
            telephonyManagerGba = new TelephonyManagerGbaMe(mAndroidContext, subId);
            parsBsfObj = new BsfInputSettingsParser("gba-me");
        } else {
            telephonyManagerGba = new TelephonyManagerGbaU(mAndroidContext, subId);
            parsBsfObj = new BsfInputSettingsParser("gba-u");
        }

        SettingsProviderImpl settingsProvider =
                parsBsfObj.parseAndFillGbaParams(mAndroidContext, subId, appType, gbaConfigManager);
        settingsProvider.setContext(mAndroidContext);

        return new GbaNetworkTask(telephonyManagerGba, nafFqdn, settingsProvider,
                nafSecureProtocolId);
    }

    private IGbaParams getGbaParamsForAuthentication(String nafFqdn, byte[] nafSecureProtocolId,
            int subId, int appType, String gbaType) {
        IGbaParams gbaParams = null;
        try {
            GbaNetworkTask gbaNetworkTask = getGbaNetworkTask(nafFqdn, nafSecureProtocolId, subId,
                    appType, gbaType);
            gbaNetworkTask.performGba();
            final GbaResult gbaResult = gbaNetworkTask.getGbaResult();
            if (gbaResult != null) {
                gbaParams = new GbaParamsImpl(gbaResult);
            }
        } catch (Throwable t) {
            GbaLog.e(TAG, "gbaBootstrap.perform() exception occurred.");
            throw new AssertionError(t);
        }
        return gbaParams;
    }

    /**
     * Performs GBA Authentication
     *
     * @param subscriptionId     the ICC card to be used for the bootstrapping authentication.
     * @param token              the identification of the authentication request.
     * @param appType            icc application type
     * @param nafUri             Network Application Function(NAF) fully qualified domain name and
     *                           the selected GBA mode.
     * @param securityProtocol   Security protocol identifier between UE and NAF
     * @param forceBootstrapping true=force bootstrapping, false=do not force
     * @return KsNaf Key, BTid and KeyLifeTimer
     */
    public IGbaParams performGbaAuthentication(int subscriptionId, int token, int appType,
            String nafUri, byte[] securityProtocol, boolean forceBootstrapping) {
        IGbaParams gbaParams;
        GbaDbHelper gbaDbHelper = new GbaDbHelper(mAndroidContext);
        String nafFqdn;
        int startIndex = nafUri.indexOf("@") + 1;
        int endIndex = nafUri.indexOf(":", startIndex);
        if (endIndex != -1) {
            nafFqdn = nafUri.substring(startIndex, endIndex);
        } else {
            nafFqdn = nafUri.substring(startIndex);
        }
        NafId nafId = new NafId(nafFqdn, securityProtocol);
        String strNafId = Arrays.toString(nafId.getNafIdBin());
        String gbaMode = "";
        if (nafUri.contains("@") && nafUri.indexOf("@") > 0) {
            gbaMode = nafUri.substring(nafUri.indexOf("3"), nafUri.indexOf("@"));
        }
        GbaLog.d(TAG, "SubscriptionId: " + subscriptionId + " strNafId: " + strNafId
                + " gbaMode: " + gbaMode + " AppType :" + appType);

        if (!forceBootstrapping) {
            GbaLog.d(TAG, "Fetch data from DB if available");
            gbaParams = gbaDbHelper.getExistingData(subscriptionId, strNafId, gbaMode);

            if (gbaParams != null) {
                return gbaParams;
            }
        }

        gbaParams = getGbaParamsForAuthentication(nafFqdn, securityProtocol, subscriptionId,
                appType, gbaMode);

        if (gbaParams != null && gbaParams.getResponseCode() == 200) {
            gbaDbHelper.insertOrUpdateData(subscriptionId, gbaParams.getBTid(), gbaParams.getKsNaf(),
                    gbaParams.getKeyLifeTime(), strNafId, gbaMode);
        }
        return gbaParams;
    }
}
