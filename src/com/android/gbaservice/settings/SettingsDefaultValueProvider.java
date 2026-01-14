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
import android.text.TextUtils;

import com.android.gbaservice.GbaCarrierConfigManager;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.util.Locale;
import java.util.Objects;

class SettingsDefaultValueProvider {
    String mGbaType = null;
    GbaCarrierConfigManager mGbaCarrierConfigManager = null;
    private static final String TAG = LogTag.getTag(SettingsDefaultValueProvider.class);
    public static final String DEFAULT_UA_GBA_ME = "Bootstrapping_Client;3gpp-gba";
    public static final String DEFAULT_UA_GBA_U = "GBA-service; 0.1; 3gpp-gba-uicc";
    public static final String DEFAULT_REQUEST_URI = "/";

    SettingsDefaultValueProvider(String strGbaType,
            GbaCarrierConfigManager gbaCarrierConfigManager) {
        mGbaType = strGbaType;
        mGbaCarrierConfigManager = gbaCarrierConfigManager;
    }

    public String getDefaultReqUri() {
        GbaLog.d(TAG, "requestUri is null or empty so using default uri ");
        return DEFAULT_REQUEST_URI;
    }

    public String getDefaultUserAgentName() {
        String strUserAgent = null;
        if (mGbaType.equals("gba-me")) {
            strUserAgent = DEFAULT_UA_GBA_ME;
        } else {
            strUserAgent = DEFAULT_UA_GBA_U;
        }

        return strUserAgent;
    }

    public String generateBsfFullDnsName(Context context, int appType, int subId) {
        String urlAddress = null;
        String uriString = "bsf.";

        TelephonyManager tm = Objects.requireNonNull(
                context.getSystemService(TelephonyManager.class)).createForSubscriptionId(subId);
        String impi = "";
        if (appType == TelephonyManager.APPTYPE_ISIM) {
            try {
                impi = tm.getImsPrivateUserIdentity();
            } catch (Exception e) {
                GbaLog.e(TAG, "Exception in getImsPrivateUserIdentity: " + e.getMessage());
            }
        }

        // Set GBA ROOT URI based on 3GPP TS 23.003
        // For ISIM case
        if (!TextUtils.isEmpty(impi)) {
            String substringImpi = impi.substring(impi.lastIndexOf("@") + 1);
            GbaLog.d(TAG, "substring of IMPI : " + substringImpi);
            if (substringImpi.contains("3gppnetwork.org")) {
                urlAddress = uriString
                        + substringImpi.replace("3gppnetwork.org", "pub.3gppnetwork.org");
            } else {
                urlAddress = uriString + substringImpi;
            }
        } else {
            // For USIM case
            int mnc = -1;
            int mcc = -1;

            try {
                String simOperator = tm.getSimOperator();

                if (!TextUtils.isEmpty(simOperator)) {
                    mcc = Integer.parseInt(simOperator.substring(0, 3));
                    mnc = Integer.parseInt(simOperator.substring(3));
                }
                if (mnc != -1 && mcc != -1) {
                    if (mGbaCarrierConfigManager.isIncludeImsPrefixInUrl()) {
                        uriString = uriString.concat("ims.");
                    }
                    urlAddress = String.format(Locale.US, uriString
                            + "mnc%03d.mcc%03d.pub.3gppnetwork.org", mnc, mcc);
                } else {
                    GbaLog.d(TAG, "Invalid mnc & mcc value");
                    return null;
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
                GbaLog.e(TAG, e.toString());
                return null;
            }
        }
        GbaLog.d(TAG, "urlAddress : " + urlAddress);
        return urlAddress;
    }
}
