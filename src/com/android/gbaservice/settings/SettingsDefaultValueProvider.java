package com.android.gbaservice.settings;

import android.content.Context;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import java.util.Locale;

class SettingsDefaultValueProvider {

    String mGbaType = null;
    private static final String TAG = LogTag.getTag(SettingsDefaultValueProvider.class);

    SettingsDefaultValueProvider(String strGbaType) {
        mGbaType = strGbaType;
    }
    interface IsettingsCommonConstants {
        String DEFAULT_REQUEST_URI = "/";
        String DEFAULT_MSISDN = "0";
        String DEFAULT_SCHEMA = "http";
        String DEFAULT_UAVERSION = "Release 1";
        int DEFAULT_PORT = 80;

    }
    class GbaMeDefaultValueProvider implements IsettingsCommonConstants {
        public static final String DEFAULT_UANAME = "Bootstrapping_Client;3gpp-gba";
    }

    class GbaUDefaultValueProvider implements IsettingsCommonConstants {
        public static final String DEFAULT_UANAME = "GBA-service; 0.1; 3gpp-gba-uicc";
    }

    public String getDefaultReqUri() {
        GbaLog.d(TAG, "requestUri is null or empty so using default uri : " +
                IsettingsCommonConstants.DEFAULT_REQUEST_URI);
        return  IsettingsCommonConstants.DEFAULT_REQUEST_URI;
    }

    public String getDefaultMsisdn() {
        GbaLog.d(TAG, "Msisdn is null or empty so using default : " +
                IsettingsCommonConstants.DEFAULT_MSISDN);
        return  IsettingsCommonConstants.DEFAULT_MSISDN;
    }

    public String getDefaultSchema() {
        GbaLog.d(TAG, "schema is null or empty so using default schema : " +
                IsettingsCommonConstants.DEFAULT_SCHEMA);
        return IsettingsCommonConstants.DEFAULT_SCHEMA;
    }

    public int getDefaultPort() {
        GbaLog.d(TAG, "port is null or empty so using default port : " +
                IsettingsCommonConstants.DEFAULT_PORT);
        return IsettingsCommonConstants.DEFAULT_PORT;
    }

    public String getDefaultUserAgentName() {
        String strUserAgent = null;
        if (mGbaType.equals("gba-me")) {
            strUserAgent =  GbaMeDefaultValueProvider.DEFAULT_UANAME;
        } else {
            strUserAgent =  GbaUDefaultValueProvider.DEFAULT_UANAME;
        }

        GbaLog.d(TAG, "user agent  is null or empty so using default agent" + strUserAgent);

        return strUserAgent;
    }

    public String generateBsfFullDnsName(Context context, int appType, int subId) {
        String urlAddr = null;
        String uriString = "bsf.ims.";

        TelephonyManager tm = (TelephonyManager)
                context.getSystemService(TelephonyManager.class).createForSubscriptionId(subId);
        String impi = tm.getIsimImpi();

        // Set XCAP ROOT URI based on 3GPP TS 23.003
        // For ISIM case
        if (appType == TelephonyManager.APPTYPE_ISIM && !TextUtils.isEmpty(impi)) {
            String substringImpi = impi.substring(impi.lastIndexOf("@") + 1, impi.length());
            GbaLog.d(TAG, "substring of IMPI : " + substringImpi);
            if (substringImpi.contains("3gppnetwork.org")) {
                urlAddr = uriString
                        + substringImpi.replace("3gppnetwork.org", "pub.3gppnetwork.org");
            } else {
                urlAddr = uriString + substringImpi;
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
                    urlAddr = String.format(Locale.US, uriString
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
        GbaLog.d(TAG, "urlAddr : " + urlAddr);
        return urlAddr;
    }
}
