/*
 * Copyright (C) 2022 The Android Open Source Project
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.CarrierConfigManager;
import android.telephony.TelephonyManager;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class GbaAuthManagerImplTest {
    @Mock
    Context mContext;
    @Mock
    TelephonyManager mTelephonyManager;
    @Mock
    CarrierConfigManager mCarrierConfigManager;
    @Mock
    GbaNetworkTask mMockGbaNetworkTask;
    GbaAuthManagerImpl mGbaAuthManagerImpl;
    int mSubscriptionId = 1;
    int mToken = 1;
    byte[] mSecurityProtocolId = new byte[]{1, 0, 0, 0, 0};

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(TelephonyManager.class)).thenReturn(mTelephonyManager);
        when(mTelephonyManager.createForSubscriptionId(anyInt())).thenReturn(mTelephonyManager);
        when(mContext.getSystemService(CarrierConfigManager.class)).thenReturn(
                mCarrierConfigManager);
        when(mCarrierConfigManager.getConfigForSubId(1)).thenReturn(null);
        mGbaAuthManagerImpl = new FakeGbaAuthManagerImpl(mContext);
    }

    @Test
    public void testPerformGbaAuthenticationForMe() {
        String nafUrl = "3GPP-bootstrapping@naf.operator.com";
        NafSessKey nafSessionKey = new NafSessKey();
        nafSessionKey.setBtid("BTid");
        nafSessionKey.setKeyLifeTime("KeyLifeTimer");
        GbaResult gbaResult = new GbaResult(nafSessionKey, 200);
        doNothing().when(mMockGbaNetworkTask).performGba();
        when(mMockGbaNetworkTask.getGbaResult()).thenReturn(gbaResult);
        IGbaParams gbaParams = mGbaAuthManagerImpl.performGbaAuthentication(mSubscriptionId, mToken,
                TelephonyManager.APPTYPE_ISIM, nafUrl, mSecurityProtocolId, true);
        assertEquals("BTid", gbaParams.getBTid());
        assertEquals("KeyLifeTimer", gbaParams.getKeyLifeTime());
    }

    @Test
    public void testPerformGbaAuthenticationForU() {
        String nafUrl = "3GPP-bootstrapping-uicc@naf.operator.com";
        NafSessKey nafSessionKey = new NafSessKey();
        nafSessionKey.setBtid("BTid");
        nafSessionKey.setKeyLifeTime("KeyLifeTimer");
        GbaResult gbaResult = new GbaResult(nafSessionKey, 200);
        doNothing().when(mMockGbaNetworkTask).performGba();
        when(mMockGbaNetworkTask.getGbaResult()).thenReturn(gbaResult);
        IGbaParams gbaParams = mGbaAuthManagerImpl.performGbaAuthentication(mSubscriptionId, mToken,
                TelephonyManager.APPTYPE_USIM, nafUrl, mSecurityProtocolId, true);
        assertEquals("BTid", gbaParams.getBTid());
        assertEquals("KeyLifeTimer", gbaParams.getKeyLifeTime());
    }

    @Test
    public void testPerformGbaAuthenticationWithFalseBootstrap() {
        String nafUrl = "3GPP-bootstrapping-uicc@naf.operator.com";
        doNothing().when(mMockGbaNetworkTask).performGba();
        when(mMockGbaNetworkTask.getGbaResult()).thenReturn(null);
        IGbaParams gbaParams = mGbaAuthManagerImpl.performGbaAuthentication(mSubscriptionId, mToken,
                TelephonyManager.APPTYPE_USIM, nafUrl, mSecurityProtocolId, false);
        assertNull(gbaParams);
    }

    @Test
    public void testPerformGbaAuthenticationReturnNull() {
        String nafUrl = "3GPP-bootstrapping-uicc@naf.operator.com";
        doNothing().when(mMockGbaNetworkTask).performGba();
        when(mMockGbaNetworkTask.getGbaResult()).thenReturn(null);
        IGbaParams gbaParams = mGbaAuthManagerImpl.performGbaAuthentication(mSubscriptionId, mToken,
                TelephonyManager.APPTYPE_USIM, nafUrl, mSecurityProtocolId, true);
        assertNull(gbaParams);
    }

    @Test
    public void testGetGbaNetworkTaskForMe() {
        String nafUrl = "3GPP-bootstrapping@naf.operator.com";
        mGbaAuthManagerImpl = new GbaAuthManagerImpl(mContext);
        IGbaParams gbaParams = mGbaAuthManagerImpl.performGbaAuthentication(mSubscriptionId, mToken,
                TelephonyManager.APPTYPE_ISIM, nafUrl, mSecurityProtocolId, true);
        assertEquals(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE,
                gbaParams.getResponseCode());
    }

    @Test
    public void testGetGbaNetworkTaskForU() {
        String nafUrl = "3GPP-bootstrapping-uicc@naf.operator.com";
        mGbaAuthManagerImpl = new GbaAuthManagerImpl(mContext);
        IGbaParams gbaParams = mGbaAuthManagerImpl.performGbaAuthentication(mSubscriptionId, mToken,
                TelephonyManager.APPTYPE_USIM, nafUrl, mSecurityProtocolId, true);
        assertEquals(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE,
                gbaParams.getResponseCode());
    }

    class FakeGbaAuthManagerImpl extends GbaAuthManagerImpl {
        FakeGbaAuthManagerImpl(Context context) {
            super(context);
        }

        @Override
        protected GbaNetworkTask getGbaNetworkTask(String nafFqdn, byte[] nafSecureProtocolId,
                int subId, int appType, String gbaType) {
            return mMockGbaNetworkTask;
        }
    }
}
