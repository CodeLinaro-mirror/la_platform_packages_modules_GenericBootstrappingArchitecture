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

package com.android.gbaservice.bootstrapping.bsfclient;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.CarrierConfigManager;
import android.telephony.TelephonyManager;

import androidx.test.core.app.ApplicationProvider;

import com.android.gbaservice.GbaCarrierConfigManager;
import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.settings.BsfInputSettingsParser;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.util.data.DataApp2Stack;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.TimeZone;

public class BsfReqInitialTest {
    @Mock
    TelephonyManagerGbaMe mTelephonyManagerGbaMe;
    @Mock
    TelephonyManager mTelephonyManager;
    @Mock
    CarrierConfigManager mConfigManager;
    @Mock
    GbaCarrierConfigManager mGbaCarrierConfigManager;
    @Mock
    Context mContext;
    SettingsProviderImpl mSettingsProvider;
    Username mUsername = new Username("405861091690343@ims.mnc861.mcc405.3gppnetwork.org");
    final String mImei = "357439510069023";
    int mSubId = 1;
    int mAppType = 5;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(TelephonyManager.class)).thenReturn(mTelephonyManager);
        when(mTelephonyManager.createForSubscriptionId(anyInt())).thenReturn(mTelephonyManager);
        when(mContext.getSystemService(CarrierConfigManager.class)).thenReturn(mConfigManager);
        when(mConfigManager.getConfigForSubId(1)).thenReturn(null);
        mTelephonyManagerGbaMe = new TelephonyManagerGbaMe(mContext, 1);
        when(mTelephonyManager.getImsPrivateUserIdentity())
                .thenReturn("405861091690343@ims.mnc861.mcc405.3gppnetwork.org");
    }

    @Test
    public void testBuildCustomForGbaMe() {
        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-me");
        doReturn(true).when(mGbaCarrierConfigManager).isIncludePortInHostHeader();
        mSettingsProvider = parsBsfObj.parseAndFillGbaParams(mContext, mSubId, mAppType,
                mGbaCarrierConfigManager);
        mSettingsProvider.setContext(mContext);
        BsfReqInitial bsfReqInitial = new BsfReqInitial(mSettingsProvider.getBsfSettings(),
                mUsername, mSettingsProvider.getUserAgentSettings(), GbaType.GBA_ME, mImei);
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        String dateTimeString = sdf.format(System.currentTimeMillis());
        DataApp2Stack dataSource = bsfReqInitial.build();
        assertEquals("bsf.ims.mnc861.mcc405.pub.3gppnetwork.org:80", dataSource.getHost());
        assertEquals("Bootstrapping_Client;3gpp-gba; Release 1; 3gpp-gba-tmpi",
                dataSource.getUserAgent());
        assertEquals(dateTimeString, dataSource.getDate());
        assertEquals("*/*", dataSource.getAccept());
        assertEquals("Digest username=\"405861091690343@ims.mnc861.mcc405.3gppnetwork.org\", "
                        + "realm=\"\", nonce=\"\", uri=\"/\", response=\"\"",
                dataSource.getAuthorization());
        assertNull(dataSource.getXimei());
    }

    @Test
    public void testBuildCustomForGbaU() {
        doReturn("X-TMUS-IMEI").when(mGbaCarrierConfigManager).getXimeiHeader();
        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-u");
        mSettingsProvider = parsBsfObj.parseAndFillGbaParams(mContext, mSubId, mAppType,
                mGbaCarrierConfigManager);
        mSettingsProvider.setContext(mContext);
        BsfReqInitial bsfReqInitial = new BsfReqInitial(mSettingsProvider.getBsfSettings(),
                mUsername, mSettingsProvider.getUserAgentSettings(), GbaType.GBA_U, mImei);
        DataApp2Stack dataSource = bsfReqInitial.build();
        assertEquals("GBA-service; 0.1; 3gpp-gba-uicc; Release 1; 3gpp-gba-tmpi",
                dataSource.getUserAgent());
        assertEquals("Digest username=\"405861091690343@ims.mnc861.mcc405.3gppnetwork.org\", "
                        + "realm=\"\", nonce=\"\", uri=\"/\", response=\"\"",
                dataSource.getAuthorization());
        assertEquals(mImei, dataSource.getXimei());
    }
}
