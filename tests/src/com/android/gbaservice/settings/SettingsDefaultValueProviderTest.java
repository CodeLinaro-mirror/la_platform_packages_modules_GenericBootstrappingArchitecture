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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.TelephonyManager;

import androidx.test.core.app.ApplicationProvider;

import com.android.gbaservice.GbaCarrierConfigManager;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class SettingsDefaultValueProviderTest {
    private SettingsDefaultValueProvider mSettingsDefaultValueProvider;
    String mDefaultUri = "/";
    String mDefaultUaMe = "Bootstrapping_Client;3gpp-gba";
    String mDefaultUaU = "GBA-service; 0.1; 3gpp-gba-uicc";
    String mDefaultImpi = "001010123456789@ims.mnc001.mcc001.3gppnetwork.org";

    @Mock
    private Context mContext;
    @Mock
    private TelephonyManager mTelephonyManager;
    @Mock
    private GbaCarrierConfigManager mGbaCarrierConfigManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(TelephonyManager.class)).thenReturn(mTelephonyManager);
        when(mTelephonyManager.createForSubscriptionId(anyInt())).thenReturn(mTelephonyManager);
        mSettingsDefaultValueProvider = new SettingsDefaultValueProvider("gba-me",
                mGbaCarrierConfigManager);
    }

    @Test
    public void testGetDefaultReqUri() {
        assertEquals(mDefaultUri, mSettingsDefaultValueProvider.getDefaultReqUri());
    }

    @Test
    public void testGetDefaultUserAgentNameForMe() {
        mSettingsDefaultValueProvider = new SettingsDefaultValueProvider("gba-me",
                mGbaCarrierConfigManager);
        assertEquals(mDefaultUaMe, mSettingsDefaultValueProvider.getDefaultUserAgentName());
    }

    @Test
    public void testGetDefaultUserAgentNameForU() {
        mSettingsDefaultValueProvider = new SettingsDefaultValueProvider("gba-u",
                mGbaCarrierConfigManager);
        assertEquals(mDefaultUaU, mSettingsDefaultValueProvider.getDefaultUserAgentName());
    }

    @Test
    public void testGenerateBsfFullDnsNameForISIM() {
        when(mTelephonyManager.getImsPrivateUserIdentity()).thenReturn(mDefaultImpi);
        String bsfFullDnsName =
                mSettingsDefaultValueProvider.generateBsfFullDnsName(
                        mContext, TelephonyManager.APPTYPE_ISIM, 1);
        assertEquals("bsf.ims.mnc001.mcc001.pub.3gppnetwork.org", bsfFullDnsName);
    }

    @Test
    public void testGenerateBsfFullDnsNameForISIMWhenPrivateUidFromSimIsEmpty() {
        when(mTelephonyManager.getImsPrivateUserIdentity()).thenReturn("");
        when(mTelephonyManager.getSimOperator()).thenReturn("00101");
        String bsfFullDnsName =
                mSettingsDefaultValueProvider.generateBsfFullDnsName(
                        mContext, TelephonyManager.APPTYPE_ISIM, 1);
        assertEquals("bsf.mnc001.mcc001.pub.3gppnetwork.org", bsfFullDnsName);
    }

    @Test
    public void testGenerateBsfFullDnsNameForISIMWhenExceptionIsThrown() {
        when(mTelephonyManager.getImsPrivateUserIdentity()).thenThrow(new RuntimeException());
        when(mTelephonyManager.getSimOperator()).thenReturn("00101");
        String bsfFullDnsName =
                mSettingsDefaultValueProvider.generateBsfFullDnsName(
                        mContext, TelephonyManager.APPTYPE_ISIM, 1);
        assertEquals("bsf.mnc001.mcc001.pub.3gppnetwork.org", bsfFullDnsName);
    }

    @Test
    public void testGenerateBsfFullDnsNameForUSIM() {
        when(mTelephonyManager.getSimOperator()).thenReturn("00101");
        String bsfFullDnsName =
                mSettingsDefaultValueProvider.generateBsfFullDnsName(
                        mContext, TelephonyManager.APPTYPE_USIM, 1);
        assertEquals("bsf.mnc001.mcc001.pub.3gppnetwork.org", bsfFullDnsName);
    }

    @Test
    public void testGenerateBsfFullDnsNameNullCaseForUSIM() {
        when(mTelephonyManager.getSimOperator()).thenReturn("");
        String bsfFullDnsName =
                mSettingsDefaultValueProvider.generateBsfFullDnsName(
                        mContext, TelephonyManager.APPTYPE_USIM, 1);
        assertNull(bsfFullDnsName);
    }

    @Test
    public void testGenerateBsfFullDnsNameForUSIM_isIncludeImsPrefixInUrl() {
        doReturn(true).when(mGbaCarrierConfigManager).isIncludeImsPrefixInUrl();
        when(mTelephonyManager.getSimOperator()).thenReturn("00101");
        String bsfFullDnsName =
                mSettingsDefaultValueProvider.generateBsfFullDnsName(
                        mContext, TelephonyManager.APPTYPE_USIM, 1);
        assertEquals("bsf.ims.mnc001.mcc001.pub.3gppnetwork.org", bsfFullDnsName);
    }
}
