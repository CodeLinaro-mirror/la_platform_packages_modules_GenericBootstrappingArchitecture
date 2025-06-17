/*
 * Copyright (C) 2025 The Android Open Source Project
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

import static android.telephony.TelephonyManager.UNKNOWN_CARRIER_ID;

import android.content.Context;
import android.os.PersistableBundle;
import android.telephony.Rlog;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Xml;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.GbaUtils;
import com.android.gbaservice.util.LogTag;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.io.InputStream;

public class GbaCarrierConfigManager {
    private static final String TAG = LogTag.getTag(GbaCarrierConfigManager.class);
    private static final String CARRIER_ID_PREFIX = "carrier_config_carrierid_";
    private static final String KEY_PREFIX = "bsf.";
    private static final String KEY_XIMEI_HEADER = KEY_PREFIX + "ximei_header";
    private static final String KEY_INCLUDE_PORT_IN_HOST_HEADER =
            KEY_PREFIX + "include_port_in_host_header_bool";
    private static final String KEY_INCLUDE_IMS_PREFIX_IN_URL =
            KEY_PREFIX + "include_ims_prefix_in_url_bool";

    private final int mSubId;
    private final Context mContext;
    private String mXimeiHeader;
    private boolean mIncludePortInHostHeader;
    private boolean mIncludeImsPrefix;

    /** The default value for every variable. */
    private static final PersistableBundle sDefaults;

    static {
        sDefaults = new PersistableBundle();
        sDefaults.putString(KEY_XIMEI_HEADER, "");
        sDefaults.putBoolean(KEY_INCLUDE_PORT_IN_HOST_HEADER, true);
        sDefaults.putBoolean(KEY_INCLUDE_IMS_PREFIX_IN_URL, false);
    }

    GbaCarrierConfigManager(int subId, Context context) {
        mSubId = subId;
        mContext = context;
        loadGbaConfigurations(GbaUtils.getCarrierId(mContext, mSubId));
    }

    /** Below API is used for Loading the carrier configurations based on Carrier ID */
    public void loadGbaConfigurations(int carrierId) {
        if (carrierId == UNKNOWN_CARRIER_ID) {
            return;
        }

        if (!SubscriptionManager.isValidSubscriptionId(mSubId)) {
            return;
        }

        PersistableBundle assetConfigBundle = readFromAssets(carrierId);
        GbaLog.d(TAG, "AssetConfig Bundle for SubId: " + mSubId + assetConfigBundle);

        if (assetConfigBundle != null) {
            mXimeiHeader = getStringConfig(assetConfigBundle, KEY_XIMEI_HEADER);
            mIncludePortInHostHeader = getBooleanConfig(assetConfigBundle,
                    KEY_INCLUDE_PORT_IN_HOST_HEADER);
            mIncludeImsPrefix = getBooleanConfig(assetConfigBundle, KEY_INCLUDE_IMS_PREFIX_IN_URL);
        }
    }

    private synchronized String getStringConfig(PersistableBundle bundleAsset, String configKey) {
        if (bundleAsset == null || bundleAsset.getString(configKey) == null) {
            return sDefaults.getString(configKey);
        } else {
            return bundleAsset.getString(configKey);
        }
    }

    private synchronized boolean getBooleanConfig(PersistableBundle bundleAsset, String configKey) {
        if (bundleAsset == null) {
            return sDefaults.getBoolean(configKey);
        } else {
            return bundleAsset.getBoolean(configKey, sDefaults.getBoolean(configKey));
        }
    }

    /**
     * This method returns XIMEI header name to be added in HTTP requests.
     *
     * @return XIMEI configuration value if it's not empty.
     */
    public String getXimeiHeader() {
        return mXimeiHeader;
    }

    /**
     * This method specifies whether to add Port in Host Header or not.
     *
     * @return {@code true} if the carrier supports port number in Host header,
     *     {@code false} otherwise.
     */
    public boolean isIncludePortInHostHeader() {
        return mIncludePortInHostHeader;
    }

    /**
     * This method specifies whether to add the "ims" prefix in URL address or not.
     *
     * @return {@code true} if operator supports "ims" prefix in URL address,
     *     {@code false} otherwise.
     */
    public boolean isIncludeImsPrefixInUrl() {
        return mIncludeImsPrefix;
    }

    private synchronized PersistableBundle readFromAssets(int carrierId) {
        PersistableBundle bundleFromAssets = new PersistableBundle();
        String assetPrefix = CARRIER_ID_PREFIX + carrierId + "_";

        if (carrierId == TelephonyManager.UNKNOWN_CARRIER_ID) {
            return null;
        }

        try {
            String[] assetList = mContext.getAssets().list("");
            if (assetList == null) {
                return bundleFromAssets;
            }

            for (String fileName : assetList) {
                if (fileName.startsWith(assetPrefix)) {
                    slog("matched file: " + fileName);
                    XmlPullParser parser = Xml.newPullParser();
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);

                    InputStream input = mContext.getAssets().open(fileName);
                    parser.setInput(input, "utf-8");
                    bundleFromAssets = readConfigFromXml(parser);
                    input.close();
                    break;
                }
            }
        } catch (Exception e) {
            sloge("Error: " + e);
        }
        return bundleFromAssets;
    }

    private static PersistableBundle readConfigFromXml(XmlPullParser parser)
            throws IOException, XmlPullParserException {
        PersistableBundle bundleFromXml = new PersistableBundle();

        if (parser == null) {
            slog("parser is null");
            return bundleFromXml;
        }

        int event;
        while (((event = parser.next()) != XmlPullParser.END_DOCUMENT)) {
            if (event == XmlPullParser.START_TAG && "carrier_config".equals(parser.getName())) {
                PersistableBundle configFragment = PersistableBundle.restoreFromXml(parser);
                slog("bundle created : " + configFragment);
                bundleFromXml.putAll(configFragment);
            }
        }
        return bundleFromXml;
    }

    protected static void sloge(String log) {
        Rlog.e(GbaUtils.class.getSimpleName(), log);
    }

    protected static void slog(String log) {
        Rlog.d(GbaUtils.class.getSimpleName(), log);
    }
}
