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

    private final int mSlotIndex;
    private final Context mContext;
    private String mXimeiHeader;

    /** The default value for every variable. */
    private static final PersistableBundle sDefaults;

    static {
        sDefaults = new PersistableBundle();
        sDefaults.putString(KEY_XIMEI_HEADER, "");
    }

    GbaCarrierConfigManager(int slotIndex, Context context) {
        mSlotIndex = slotIndex;
        mContext = context;
        loadGbaConfigurations(GbaUtils.getCarrierId(mContext, mSlotIndex));
    }

    /** Below API is used for Loading the carrier configurations based on Carrier ID */
    public void loadGbaConfigurations(int carrierId) {
        if (carrierId == UNKNOWN_CARRIER_ID) {
            return;
        }

        if (!SubscriptionManager.isValidSubscriptionId(GbaUtils.getSubId(mContext, mSlotIndex))) {
            return;
        }

        PersistableBundle assetConfigBundle = readFromAssets(carrierId);
        GbaLog.d(TAG, "AssetConfig Bundle for Slot: " + mSlotIndex + assetConfigBundle);

        if (assetConfigBundle != null) {
            mXimeiHeader = getStringConfig(assetConfigBundle, KEY_XIMEI_HEADER);
        }
    }

    private synchronized String getStringConfig(PersistableBundle bundleAsset, String configKey) {
        if (bundleAsset == null || bundleAsset.getString(configKey) == null) {
            return sDefaults.getString(configKey);
        } else {
            return bundleAsset.getString(configKey);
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
