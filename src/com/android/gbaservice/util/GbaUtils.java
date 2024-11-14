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

package com.android.gbaservice.util;

import android.content.Context;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

/** This class contains GenericBootstrappingArchitecture specific utility functions */
public class GbaUtils {

    /**
     * Returns the current Subscription ID associated with a given Slot ID and Context.
     */
    public static int getSubId(Context context, int slotId) {
        int subId;
        try {
            subId = getSubscriptionInfo(context, slotId).getSubscriptionId();
        } catch (IllegalStateException e) {
            subId = SubscriptionManager.INVALID_SUBSCRIPTION_ID;
        }
        return subId;
    }

    /**
     * Returns the current Carrier ID associated with a given Slot ID and Context.
     */
    public static int getCarrierId(Context context, int slotId) {
        TelephonyManager tm = context.getSystemService(TelephonyManager.class);
        if (tm != null) {
            tm = tm.createForSubscriptionId(getSubId(context, slotId));
            return tm.getSimSpecificCarrierId();
        }
        return TelephonyManager.UNKNOWN_CARRIER_ID;
    }

    private static SubscriptionInfo getSubscriptionInfo(Context context, int slotId)
            throws IllegalStateException {
        SubscriptionManager sm = context.getSystemService(SubscriptionManager.class);
        SubscriptionInfo info = sm.getActiveSubscriptionInfoForSimSlotIndex(slotId);

        if (info == null) {
            throw new IllegalStateException("Subscription info is null.");
        }

        return info;
    }
}
