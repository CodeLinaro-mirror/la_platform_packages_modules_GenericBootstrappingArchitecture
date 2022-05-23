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
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.CarrierConfigManager;
import android.telephony.TelephonyManager;
import android.util.Base64;

import androidx.test.core.app.ApplicationProvider;

import com.android.gbaservice.BsfId;
import com.android.gbaservice.NafId;
import com.android.gbaservice.NafKeyName;
import com.android.gbaservice.NafSessKey;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.settings.BsfInputSettingsParser;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.telephony.IAutsAndResProvider;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.util.FastHex;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class BootstrappingGbaMeTest {
    BootstrappingGbaMe mBootstrappingGbaMe;
    @Mock TelephonyManagerGbaMe mTelephonyManagerGbaMe;
    @Mock TelephonyManager mTelephonyManager;
    @Mock CarrierConfigManager mConfigManager;
    @Mock Context mContext;
    final byte[] mAutn = FastHex.toBytes("395CC49B6A7A0000764D8343346B5EA0");
    final byte[] mRand = FastHex.toBytes("3856F5822A901AD0C3758C13B4D6E718");
    SettingsProviderImpl mSettingsProvider;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        int slotId = 1;
        int appTypeIsim = 5;
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(TelephonyManager.class)).thenReturn(mTelephonyManager);
        when(mTelephonyManager.createForSubscriptionId(anyInt())).thenReturn(mTelephonyManager);
        when(mContext.getSystemService(CarrierConfigManager.class)).thenReturn(mConfigManager);
        when(mConfigManager.getConfigForSubId(1)).thenReturn(null);
        when(mTelephonyManager.getIsimImpi())
                .thenReturn("405861091690343@ims.mnc861.mcc405.3gppnetwork.org");
        mTelephonyManagerGbaMe = new TelephonyManagerGbaMe(mContext, slotId);
        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-me");
        mSettingsProvider = parsBsfObj.parseAndFillGbaParams(mContext, slotId, appTypeIsim);
        mSettingsProvider.setContext(mContext);
        mBootstrappingGbaMe = new BootstrappingGbaMe(mSettingsProvider, mTelephonyManagerGbaMe);
    }

    @Test
    public void testBootstrappingMeThrowsExceptionIfTelephonyManagerGbaMeIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    new BootstrappingGbaMe(mSettingsProvider, null);
                });
    }

    @Test
    public void testCalculateAuthAndRes() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wU4VvWCKgU5XMSbagSDQzRr");
        IAutsAndResProvider akaResponse = mBootstrappingGbaMe.calculateAuthAndRes(mRand, mAutn);
        assertEquals("3856f5822a", FastHex.toStrLo(akaResponse.getRes()));
        assertNull(akaResponse.getAuts());
    }

    @Test
    public void testCalculateAuthAndResReturnNull() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn(null);
        IAutsAndResProvider akaResponse = mBootstrappingGbaMe.calculateAuthAndRes(mRand, mAutn);
        assertNull(akaResponse);
    }

    @Test
    public void testCalculateNafKey() {
        testCalculateAuthAndRes();
        NafSessKey nafSessionKey = new NafSessKey();
        NafId nafId = new NafId(mRand);
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wU4VvWCKgU5XMSbagSDQzRr");
        mBootstrappingGbaMe.calculateNafKey(nafId, mRand, nafSessionKey);
        assertEquals("5e027640eb9620a066c73530445f7bd2d31445b2ee64dc7d2512fb17d8f0a245",
                FastHex.toStrLo(nafSessionKey.getKey()));
        assertEquals(NafKeyName.KS_NAF, nafSessionKey.getNafKeyName());
    }

    @Test
    public void testCalculateNafKeyThrowsIllegalArgumentException() {
        NafId nafId = new NafId(mRand);
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    mBootstrappingGbaMe.calculateNafKey(nafId, mRand, null);
                });
    }

    @Test
    public void testCalculateNafKeyThrowsIllegalStateException() {
        NafId nafId = new NafId(mRand);
        NafSessKey nafSessionKey = new NafSessKey();
        assertThrows(
                IllegalStateException.class,
                () -> {
                    mBootstrappingGbaMe.calculateNafKey(nafId, mRand, nafSessionKey);
                });
    }

    @Test
    public void testRecalculateTmpi() {
        byte[] kdfTmpi =
                FastHex.toBytes("5e027640eb9620a066c73530445f7bd2d31445b2ee64dc7d2512fb17d8f0a245");
        byte[] res = new byte[24];
        System.arraycopy(kdfTmpi, 0, res, 0, 24);
        String result = Base64.encodeToString(res, Base64.DEFAULT) + "@tmpi.bsf.3gppnetwork.org";
        testCalculateAuthAndRes();
        BsfId bsfId = new BsfId(mRand);
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2xk4VvWCKpAa0MN1jBO01ucYEDlcxJtqegAAdk2DQzRrXqA=");
        mBootstrappingGbaMe.recalculateTmpi(mRand, bsfId);
        assertEquals(result, mBootstrappingGbaMe.mTmpiProvider.getTmpiValue());
    }

    @Test
    public void testGetGbaType() {
        assertEquals(GbaType.GBA_ME, mBootstrappingGbaMe.getGbaType());
    }
}
