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
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.CarrierConfigManager;
import android.telephony.TelephonyManager;

import androidx.test.core.app.ApplicationProvider;

import com.android.gbaservice.GbaCarrierConfigManager;
import com.android.gbaservice.bootstrapping.aka.Algorithm;
import com.android.gbaservice.bootstrapping.aka.Qop;
import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.bootstrapping.wrappers.Auts;
import com.android.gbaservice.bootstrapping.wrappers.CNonce;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.bootstrapping.wrappers.Nc;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;
import com.android.gbaservice.settings.BsfInputSettingsParser;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.util.data.DataApp2Stack;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class BsfReqFinalTest {
    @Mock
    TelephonyManagerGbaMe mTelephonyManagerGbaMe;
    @Mock
    TelephonyManager mTelephonyManager;
    @Mock
    CarrierConfigManager mConfigManager;
    @Mock
    Context mContext;
    @Mock
    GbaCarrierConfigManager mGbaCarrierConfigManager;
    SettingsProviderImpl mSettingsProvider;
    Username mUsername = new Username("405861091690343@ims.mnc861.mcc405.3gppnetwork.org");
    final byte[] mAutn = FastHex.toBytes("395CC49B6A7A0000764D8343346B5EA0");
    final byte[] mRand = FastHex.toBytes("3856F5822A901AD0C3758C13B4D6E718");
    final String mImei = "357439510069023";
    Nc mNc = Nc.createNext();
    CNonce mCNonce = CNonce.create("CNONCE");
    Qop mQop = Qop.parseServerQop("auth-int");
    Algorithm mAlgorithm = Algorithm.parseServerAlgorithm("MD5");
    String mRealm = "bsf.ims.mnc861.mcc405.pub.3gppnetwork.org";
    Nonce mNonce = new Nonce(mRand, mAutn, null, null);
    Auts mAuts = new Auts(mAutn);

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
        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-me");
        doReturn("").when(mGbaCarrierConfigManager).getXimeiHeader();
        doReturn(true).when(mGbaCarrierConfigManager).isIncludePortInHostHeader();
        mSettingsProvider = parsBsfObj.parseAndFillGbaParams(mContext, 1, 5,
                mGbaCarrierConfigManager);
        mSettingsProvider.setContext(mContext);
    }

    @Test
    public void testBuildCustom() {
        BsfReqFinal bsfReqFinal = new BsfReqFinal(mSettingsProvider.getBsfSettings(), mUsername,
                mSettingsProvider.getUserAgentSettings(), GbaType.GBA_ME,
                "4a80fbafa5db7f60e6fa63557585b3d0", mNc, mCNonce, mQop, mAlgorithm, mRealm, mNonce,
                null, mImei, mAuts);
        DataApp2Stack dataSource = bsfReqFinal.build();
        assertEquals("bsf.ims.mnc861.mcc405.pub.3gppnetwork.org:80", dataSource.getHost());
        assertEquals("Bootstrapping_Client;3gpp-gba; Release 1; 3gpp-gba-tmpi",
                dataSource.getUserAgent());
        assertEquals("*/*", dataSource.getAccept());
        assertEquals("Digest username=\"405861091690343@ims.mnc861.mcc405.3gppnetwork.org\", "
                        + "realm=\"bsf.ims.mnc861.mcc405.pub.3gppnetwork.org\", nonce=\"\", "
                        + "uri=\"/\", qop=auth-int, nc=00000001, cnonce=\"CNONCE\", "
                        + "response=\"4a80fbafa5db7f60e6fa63557585b3d0\", opaque=\"\", "
                        + "algorithm=MD5, auts=\"OVzEm2p6AAB2TYNDNGteoA==\"",
                dataSource.getAuthorization());
        assertEquals(null, dataSource.getXimei());
    }

    @Test
    public void testValidateNcThrowsException() {
        Nc invalidNc = null;
        BsfReqFinal bsfReqFinal = new BsfReqFinal(mSettingsProvider.getBsfSettings(), mUsername,
                mSettingsProvider.getUserAgentSettings(), GbaType.GBA_ME,
                "4a80fbafa5db7f60e6fa63557585b3d0", invalidNc, mCNonce, mQop, mAlgorithm, mRealm,
                mNonce, null, mImei, mAuts);
        assertThrows(IllegalStateException.class, bsfReqFinal::build);
    }

    @Test
    public void testValidateResponseThrowsException() {
        String invalidResponse = null;
        BsfReqFinal bsfReqFinal = new BsfReqFinal(mSettingsProvider.getBsfSettings(), mUsername,
                mSettingsProvider.getUserAgentSettings(), GbaType.GBA_ME, invalidResponse,
                mNc, mCNonce, mQop, mAlgorithm, mRealm, mNonce, null, mImei, mAuts);
        assertThrows(IllegalStateException.class, bsfReqFinal::build);
    }

    @Test
    public void testNonceExceptionForNullRand() {
        assertThrows(IllegalArgumentException.class, () -> new Nonce(null, mAutn, null, null));
    }

    @Test
    public void testNonceExceptionForNullAutn() {
        assertThrows(IllegalArgumentException.class, () -> new Nonce(mRand, null, null, null));
    }
}
