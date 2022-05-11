package com.android.gbaservice;

import android.content.Context;
import android.telephony.TelephonyManager;
import android.telephony.SubscriptionManager;
import android.net.Uri;
import android.util.Log;

import com.android.gbaservice.GbaResult;
import com.android.gbaservice.GbaDbHelper;
import com.android.gbaservice.NafId;
import com.android.gbaservice.NafSessKey;
import com.android.gbaservice.telephony.TelephonyManagerGba;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.telephony.TelephonyManagerGbaU;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.GbaUUaSessionParamsImpl;
import com.android.gbaservice.GbaParamsImpl;
import com.android.gbaservice.settings.ISettingsProvider;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.settings.BsfInputSettingsParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;

public class GbaAuthManagerImpl {
    private static final String TAG = LogTag.getTag(GbaAuthManagerImpl.class);
    private final Context androidContext;

    public GbaAuthManagerImpl(final Context androidContext) {
        this.androidContext = androidContext;
    }

    private IGbaParams performGbaUAuthentication(String nafFqdn, byte[] nafSecurProtocolId,
            int subId, int appType) {
        IGbaParams paramsImpl = null;
        int slotId = SubscriptionManager.getSlotIndex(subId);

        Log.d(TAG, "performGbaUAuthentication() method started");
        final TelephonyManagerGbaU telephonySupportGbaU
                = new TelephonyManagerGbaU(androidContext, slotId);

        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-u");
        SettingsProviderImpl settingsProvider =
                parsBsfObj.parseAndFillGbaParams(androidContext, subId, appType);

        settingsProvider.setContext(this.androidContext);
        Log.d(TAG, "performGbaUAuthentication: nafFqdn ="+nafFqdn);

        try {
            GbaNetworkTask gbaNetworkTaskU
                    = new GbaNetworkTask(telephonySupportGbaU, nafFqdn, settingsProvider,
                    nafSecurProtocolId);

            gbaNetworkTaskU.performGba(GBAMode.getValGbaU());
            final GbaResult gbaResult = gbaNetworkTaskU.getGbaResult();
            if (gbaResult != null) {
                paramsImpl = new GbaParamsImpl(gbaResult);
            }
        }
        catch (Throwable t) {
            Log.e(TAG, "gbaBootstrap.perform() exception occurred.");
            throw new AssertionError(t);
        }

        Log.i(TAG, "performGbaUAuthentication()#finished");
        return paramsImpl;
    }

    private IGbaParams performGbaMeAuthentication(String nafFqdn, byte[] nafSecurProtocolId,
            int subId, int appType) {
        IGbaParams paramsImpl = null;
        int slotId = SubscriptionManager.getSlotIndex(subId);

        Log.i(TAG, "performGbaMeAuthentication()in workspace GBA");
        final TelephonyManagerGbaMe telephonyManagerGbaMe
                = new TelephonyManagerGbaMe(androidContext, slotId);

        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-me");
        SettingsProviderImpl settingsProvider =
                parsBsfObj.parseAndFillGbaParams(androidContext, subId, appType);

        settingsProvider.setContext(androidContext);
        try {
            GbaNetworkTask gbaNetworkTaskMe
                    = new GbaNetworkTask(telephonyManagerGbaMe, nafFqdn, settingsProvider,
                    nafSecurProtocolId );

            gbaNetworkTaskMe.performGba(GBAMode.getValGbaME());
            final GbaResult gbaResult = gbaNetworkTaskMe.getGbaResult();
            if (gbaResult != null) {
                paramsImpl = new GbaParamsImpl(gbaResult);
            }
        }
        catch (Throwable t) {
            Log.e(TAG, "gbaBootstrap.perform() exception occurred.");
            throw new AssertionError(t);
        }

        Log.i(TAG, "performGbaMeAuthentication()out");
        return paramsImpl;
    }

    public IGbaParams performGbaAuthentication(int subscriptionId, int token, int appType,
            Uri nafUrl, byte[] securityProtocol, boolean forceBootstrapping) {
        IGbaParams gbaParams = null;
        int slotId = SubscriptionManager.getSlotIndex(subscriptionId);
        GbaDbHelper gbaDbHelper = new GbaDbHelper(androidContext);
        String nafUri = nafUrl.toString();
        String nafFqdn = nafUri.substring(nafUri.indexOf("@") + 1);
        NafId nafId = new NafId(nafFqdn, securityProtocol);
        String strNafId = Arrays.toString(nafId.getNafIdBin());
        String gbaMode = "";
        if (nafUri.contains("@") && nafUri.indexOf("@") > 0) {
            gbaMode = nafUri.substring(nafUri.indexOf("3"), nafUri.indexOf("@"));
        }
        Log.d(TAG, "Print SubscriptionId: " + subscriptionId + " strNafId: " + strNafId +
                " gbaMode: " + gbaMode + " APPTYPE :" + appType);

        if (forceBootstrapping == false) {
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
