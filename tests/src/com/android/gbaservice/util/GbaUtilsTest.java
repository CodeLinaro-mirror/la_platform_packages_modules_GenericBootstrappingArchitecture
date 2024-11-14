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

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class GbaUtilsTest {
    private static final int CARRIER_ID_1 = 1;
    private static final int CARRIER_ID_2 = 2;
    private static final int SUB_ID_1 = 1;
    private static final int SUB_ID_2 = 2;
    @Mock
    Context mContext;
    @Mock
    SubscriptionManager mSubscriptionManager;
    @Mock
    SubscriptionInfo mSubscriptionInfo;
    @Mock
    TelephonyManager mTelephonyManager;

    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(SubscriptionManager.class)).thenReturn(mSubscriptionManager);
        when(mContext.getSystemService(TelephonyManager.class)).thenReturn(mTelephonyManager);
        doReturn(mSubscriptionInfo, mSubscriptionInfo, null)
                .when(mSubscriptionManager)
                .getActiveSubscriptionInfoForSimSlotIndex(anyInt());
        doReturn(SUB_ID_2, SUB_ID_1).when(mSubscriptionInfo).getSubscriptionId();
    }

    @Test
    public void testGetSubId() {
        assertEquals(SUB_ID_2, GbaUtils.getSubId(mContext, 0));
        assertEquals(SUB_ID_1, GbaUtils.getSubId(mContext, 0));
        assertEquals(SubscriptionManager.INVALID_SUBSCRIPTION_ID, GbaUtils.getSubId(mContext, 0));
    }

    @Test
    public void testGetCarrierId() {
        doReturn(mTelephonyManager).when(mTelephonyManager).createForSubscriptionId(anyInt());
        doReturn(TelephonyManager.UNKNOWN_CARRIER_ID, CARRIER_ID_1, CARRIER_ID_2)
                .when(mTelephonyManager)
                .getSimSpecificCarrierId();

        assertEquals(TelephonyManager.UNKNOWN_CARRIER_ID, GbaUtils.getCarrierId(mContext, 0));
        assertEquals(CARRIER_ID_1, GbaUtils.getCarrierId(mContext, 0));
        assertEquals(CARRIER_ID_2, GbaUtils.getCarrierId(mContext, 0));

    }
}
