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
import android.net.Uri;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.android.gbaservice.settings.BsfInputSettingsParser;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.telephony.TelephonyManagerGbaU;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.util.Arrays;

public class GbaAuthManagerImpl {
    private static final String TAG = LogTag.getTag(GbaAuthManagerImpl.class);
    private final Context androidContext;

    public GbaAuthManagerImpl(final Context androidContext) {
        this.androidContext = androidContext;
    }

    private IGbaParams performGbaUAuthentication(String nafFqdn, byte[] nafSecureProtocolId,
            int subId, int appType) {
        IGbaParams paramsImpl = null;

        GbaLog.d(TAG, "performGbaUAuthentication() --- started");
        final TelephonyManagerGbaU telephonySupportGbaU =
                new TelephonyManagerGbaU(androidContext, subId);

        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-u");
        SettingsProviderImpl settingsProvider =
                parsBsfObj.parseAndFillGbaParams(androidContext, subId, appType);

        settingsProvider.setContext(this.androidContext);

        try {
            GbaNetworkTask gbaNetworkTaskU
                    = new GbaNetworkTask(telephonySupportGbaU, nafFqdn, settingsProvider,
                    nafSecureProtocolId);

            gbaNetworkTaskU.performGba(GbaMode.getValGbaU());
            final GbaResult gbaResult = gbaNetworkTaskU.getGbaResult();
            if (gbaResult != null) {
                paramsImpl = new GbaParamsImpl(gbaResult);
            }
        } catch (Throwable t) {
            GbaLog.e(TAG, "gbaBootstrap.perform() exception occurred.");
            throw new AssertionError(t);
        }

        GbaLog.i(TAG, "performGbaUAuthentication() --- finished");
        return paramsImpl;
    }

    private IGbaParams performGbaMeAuthentication(String nafFqdn, byte[] nafSecureProtocolId,
            int subId, int appType) {
        IGbaParams paramsImpl = null;

        GbaLog.i(TAG, "performGbaMeAuthentication() --- started");
        final TelephonyManagerGbaMe telephonyManagerGbaMe =
                new TelephonyManagerGbaMe(androidContext, subId);

        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-me");
        SettingsProviderImpl settingsProvider =
                parsBsfObj.parseAndFillGbaParams(androidContext, subId, appType);

        settingsProvider.setContext(androidContext);
        try {
            GbaNetworkTask gbaNetworkTaskMe
                    = new GbaNetworkTask(telephonyManagerGbaMe, nafFqdn, settingsProvider,
                    nafSecureProtocolId);

            gbaNetworkTaskMe.performGba(GbaMode.getValGbaME());
            final GbaResult gbaResult = gbaNetworkTaskMe.getGbaResult();
            if (gbaResult != null) {
                paramsImpl = new GbaParamsImpl(gbaResult);
            }
        } catch (Throwable t) {
            GbaLog.e(TAG, "gbaBootstrap.perform() exception occurred.");
            throw new AssertionError(t);
        }

        GbaLog.i(TAG, "performGbaMeAuthentication() --- finished");
        return paramsImpl;
    }

    public IGbaParams performGbaAuthentication(int subscriptionId, int token, int appType,
            Uri nafUrl, byte[] securityProtocol, boolean forceBootstrapping) {
        IGbaParams gbaParams = null;
        GbaDbHelper gbaDbHelper = new GbaDbHelper(androidContext);
        String nafUri = nafUrl.toString();
        String nafFqdn = nafUri.substring(nafUri.indexOf("@") + 1);
        NafId nafId = new NafId(nafFqdn, securityProtocol);
        String strNafId = Arrays.toString(nafId.getNafIdBin());
        String gbaMode = "";
        if (nafUri.contains("@") && nafUri.indexOf("@") > 0) {
            gbaMode = nafUri.substring(nafUri.indexOf("3"), nafUri.indexOf("@"));
        }
        GbaLog.d(TAG, "SubscriptionId: " + subscriptionId + " strNafId: " + strNafId
                + " gbaMode: " + gbaMode + " AppType :" + appType);

        if (!forceBootstrapping) {
            Log.d(TAG, "Fetch data from DB if available");
            gbaParams = gbaDbHelper.getExistingData(subscriptionId, strNafId, gbaMode);

            if (gbaParams != null) {
                return gbaParams;
            }
        }

        if (gbaMode.equals("3GPP-bootstrapping")) {
            gbaParams = performGbaMeAuthentication(nafFqdn, securityProtocol, subscriptionId,
                    appType);
        } else if (gbaMode.equals("3GPP-bootstrapping-uicc")) {
            gbaParams = performGbaUAuthentication(nafFqdn, securityProtocol, subscriptionId,
                    appType);
        } else {
            //This GBA_MODE is not supported yet.
            GbaResult result = new GbaResult(null,
                    TelephonyManager.GBA_FAILURE_REASON_FEATURE_NOT_SUPPORTED);
            gbaParams = new GbaParamsImpl(result);
            return gbaParams;
        }
        if (gbaParams != null && gbaParams.getResponseCode() == 200) {
            gbaDbHelper.insertData(subscriptionId, gbaParams.getBTid(), gbaParams.getKsNaf(),
                    gbaParams.getKeyLifeTime(), strNafId, gbaMode);
        }
        return gbaParams;
    }
}
