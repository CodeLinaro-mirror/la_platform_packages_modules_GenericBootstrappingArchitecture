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
import android.telephony.CarrierConfigManager;
import android.os.PersistableBundle;

/**
 * This class provides APIs in order to access
 * carrier configuration Parameters
 * Any new Carrier Configurations should be handled here
 */
public class CarrierConfigProvider {

    /**
     * Used to obtain the BSF PORT required for Authentication.
     * If not specified default value will be assigned {@link #80}
     */
    public static int getBsfPort(Context context, int slotId) {
        //RJIL values have been hardcoded
        //To-do implementation will done after variables are added to CarrierConfigManager
        return getKeyValue(context, slotId, 7080
                           /*CarrierConfigManager.KEY_XCAP_BSF_SERVER_PORT_INT*/);
    }

    /**
     * Used to get BSF FQDN URI required for requesting credentials.
     * If not specified default value will be assigned as per the standard
     */
    public static String getBsfFqdn(Context context, int slotId) {
        //RJIL values have been hardcoded
        //To-do implementation will done after variables are added to CarrierConfigManager
        return getKeyValueString(context, slotId, ""
                /*CarrierConfigManager.KEY_XCAP_BSF_SERVER_FQDN_STRING*/);
    }

    /**
     * Specifies the protocol required for Authentication
     * One of {@link #TCP}, or {@link #TLS}
     */
    public static String bsfTransportType(Context context, int slotId) {
        //RJIL values have been hardcoded
        //To-do implementation will done after variables are added to CarrierConfigManager
        return getKeyValueString(context, slotId,  "HTTP"
                /*CarrierConfigManager.KEY_XCAP_BSF_TRANSPORT*/);
    }

    /**
     * Specified which GBA_MODE is supported by the operator
     * One of {@link #GBA_ME}, {@link #GBA_U}, or {@link #GBA_DIGEST}
     */
    public static int getGBAMode(Context context, int slotId) {
        //RJIL values have been hardcoded
        //To-do implementation will done after variables are added to CarrierConfigManager
        return getKeyValue(context, slotId, 1 /*CarrierConfigManager.KEY_GBA_MODE_INT*/);
    }

    private static int getKeyValue(Context context, int slotId, int key) {
        CarrierConfigManager carrierConfig = context.getSystemService(CarrierConfigManager.class);
        if (carrierConfig != null) {
            //To-do implementation will done after variables are added to CarrierConfigManager
            PersistableBundle bundle = carrierConfig.getConfigForSubId(slotId);
            if (bundle != null) {
                //return bundle.getInt(key);
            }
        }
        //Return static default defined in CarrierConfigManager.
        //return CarrierConfigManager.getDefaultConfig().getInt("", key);
        return key;
    }

    private static String getKeyValueString(Context context, int slotId, String key) {
        CarrierConfigManager carrierConfig = context.getSystemService(CarrierConfigManager.class);
        if (carrierConfig != null) {
            //To-do implementation will done after variables are added to CarrierConfigManager
            PersistableBundle bundle = carrierConfig.getConfigForSubId(slotId);
            if (bundle != null) {
                //return bundle.getString(key);
            }
        }
        //Return static default defined in CarrierConfigManager.
        //return CarrierConfigManager.getDefaultConfig().getString(key);
        return key;
    }
}
