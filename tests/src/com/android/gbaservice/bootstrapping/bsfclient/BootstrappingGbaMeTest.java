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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.CarrierConfigManager;
import android.telephony.TelephonyManager;
import android.util.Base64;

import androidx.test.core.app.ApplicationProvider;

import com.android.gbaservice.BsfId;
import com.android.gbaservice.GbaCarrierConfigManager;
import com.android.gbaservice.GbaResult;
import com.android.gbaservice.NafId;
import com.android.gbaservice.NafKeyName;
import com.android.gbaservice.NafSessKey;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.http.GbaHttp;
import com.android.gbaservice.settings.BsfInputSettingsParser;
import com.android.gbaservice.settings.IBsfParams;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.telephony.IAutsAndResProvider;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.util.data.DataStack2App;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

public class BootstrappingGbaMeTest {
    @Mock
    TelephonyManagerGbaMe mTelephonyManagerGbaMe;
    @Mock
    TelephonyManager mTelephonyManager;
    @Mock
    CarrierConfigManager mConfigManager;
    @Mock
    Context mContext;
    @Mock
    GbaHttp mGbaHttpProvider;
    @Mock
    GbaCarrierConfigManager mGbaCarrierConfigManager;
    BootstrappingGbaMe mBootstrappingGbaMe;
    final byte[] mAutn = FastHex.toBytes("395CC49B6A7A0000764D8343346B5EA0");
    final byte[] mRand = FastHex.toBytes("3856F5822A901AD0C3758C13B4D6E718");
    SettingsProviderImpl mSettingsProvider;
    NafId mNafId;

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
        when(mTelephonyManager.getImsPrivateUserIdentity())
                .thenReturn("405861091690343@ims.mnc861.mcc405.3gppnetwork.org");
        doReturn("X-TMUS-IMEI").when(mGbaCarrierConfigManager).getXimeiHeader();
        mTelephonyManagerGbaMe = new TelephonyManagerGbaMe(mContext, slotId);
        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-me");
        mSettingsProvider = parsBsfObj.parseAndFillGbaParams(mContext, slotId, appTypeIsim,
                mGbaCarrierConfigManager);
        mSettingsProvider.setContext(mContext);
        mBootstrappingGbaMe = new BootstrappingGbaMe(mTelephonyManagerGbaMe, mSettingsProvider);
        mBootstrappingGbaMe.mGbaHttpProvider = mGbaHttpProvider;
        mNafId = new NafId("xcap.ims.mnc861.mcc405.pub.3gppnetwork.org",
                new byte[]{1, 0, 0, 0, 2});
    }

    @Test
    public void testBootstrappingMeThrowsExceptionIfTelephonyManagerGbaMeIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new BootstrappingGbaMe(null, mSettingsProvider));
    }

    @Test
    public void testBootstrapMe() throws IOException, NoSuchAlgorithmException {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjOanPBoNzw1BDgSUJizMGcjnGwuYAiH0QFEMeQ7jlWdm772shqborI5tgA");
        when(mGbaHttpProvider.execute(any())).thenReturn(getInitialResponse()).thenReturn(
                getFinalResponse());
        GbaResult result = mBootstrappingGbaMe.bootstrap(mNafId);
        assertEquals(200, result.getResponseCode());
        assertEquals("6KMHDBZ0fBjSvI9hD28hpw==@bsf.network.com", result.getNafSessKey().getBtid());
        assertEquals("2022-06-19T20:53:54Z", result.getNafSessKey().getKeyLifeTime());
    }

    @Test
    public void testBootstrapFailureMeThrowsExceptionForLastResponse()
            throws IOException, NoSuchAlgorithmException {
        DataStack2App invalidLastResponse = new DataStack2App();
        invalidLastResponse.setStatusCode(401);
        invalidLastResponse.setServer("BSF-Server");
        invalidLastResponse.setWWWAuthenticate(
                "Digest challenge=\"Digest\", realm=\"bsf.test.3gpp.com\", "
                        + "algorithm=\"AKAv1-MD5\", qop=\"auth-int\", "
                        + "nonce=\"o94MbTY+MMNkpAePG/jVd24yOzbEbJERo98ObjI7p9U=\", "
                        + "opaque=\"5ccc069c403ebaf9f0171e9517f30e41\"");
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjOanPBoNzw1BDgSUJizMGcjnGwuYAiH0QFEMeQ7jlWdm772shqborI5tgA");
        when(mGbaHttpProvider.execute(any())).thenReturn(getInitialResponse()).thenReturn(
                invalidLastResponse);
        GbaResult response = mBootstrappingGbaMe.bootstrap(mNafId);
        assertEquals(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE,
                response.getResponseCode());
    }

    @Test
    public void testBootstrapFailureMeForLastResponse() throws IOException,
            NoSuchAlgorithmException {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjOanPBoNzw1BDgSUJizMGcjnGwuYAiH0QFEMeQ7jlWdm772shqborI5tgA");
        DataStack2App failResponse = new DataStack2App();
        failResponse.setStatusCode(503);
        when(mGbaHttpProvider.execute(any())).thenReturn(getInitialResponse()).thenReturn(
                failResponse);
        GbaResult response = mBootstrappingGbaMe.bootstrap(mNafId);
        assertEquals(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE,
                response.getResponseCode());
    }

    @Test
    public void testBootstrapFailureMeForLastResponseWith403() throws IOException,
            NoSuchAlgorithmException {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjOanPBoNzw1BDgSUJizMGcjnGwuYAiH0QFEMeQ7jlWdm772shqborI5tgA");
        DataStack2App failResponse = new DataStack2App();
        failResponse.setStatusCode(403);
        when(mGbaHttpProvider.execute(any())).thenReturn(getInitialResponse()).thenReturn(
                failResponse);
        GbaResult response = mBootstrappingGbaMe.bootstrap(mNafId);
        assertNull(response.getNafSessKey());
    }

    @Test
    public void testBootstrapFailureMeFor403Response() throws IOException,
            NoSuchAlgorithmException {
        BsfInputSettingsParser parsBsfObj = new BsfInputSettingsParser("gba-me");
        SettingsProviderImpl settingsProvider = parsBsfObj.parseAndFillGbaParams(mContext, 1, 5,
                mGbaCarrierConfigManager);
        settingsProvider.setContext(mContext);
        IBsfParams bsfParams = settingsProvider.getBsfSettings();
        bsfParams.setBsfFullDnsName(null);
        mBootstrappingGbaMe = new BootstrappingGbaMe(mTelephonyManagerGbaMe, settingsProvider);
        mBootstrappingGbaMe.mGbaHttpProvider = mGbaHttpProvider;
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjOanPBoNzw1BDgSUJizMGcjnGwuYAiH0QFEMeQ7jlWdm772shqborI5tgA");
        DataStack2App failResponse = new DataStack2App();
        failResponse.setStatusCode(403);
        when(mGbaHttpProvider.execute(any())).thenReturn(failResponse);
        GbaResult response = mBootstrappingGbaMe.bootstrap(mNafId);
        assertNull(response.getNafSessKey());
    }

    @Test
    public void testBootstrappFailureFor503Response() throws IOException, NoSuchAlgorithmException {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjOanPBoNzw1BDgSUJizMGcjnGwuYAiH0QFEMeQ7jlWdm772shqborI5tgA");
        DataStack2App failResponse = new DataStack2App();
        failResponse.setStatusCode(503);
        when(mGbaHttpProvider.execute(any())).thenReturn(failResponse).thenReturn(failResponse);
        GbaResult response = mBootstrappingGbaMe.bootstrap(mNafId);
        assertEquals(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE,
                response.getResponseCode());
    }

    @Test
    public void testBootstrapWithNullFinalResponse() throws IOException, NoSuchAlgorithmException {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjOanPBoNzw1BDgSUJizMGcjnGwuYAiH0QFEMeQ7jlWdm772shqborI5tgA");
        when(mGbaHttpProvider.execute(any())).thenReturn(getInitialResponse()).thenReturn(null);
        GbaResult response = mBootstrappingGbaMe.bootstrap(mNafId);
        assertEquals(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE,
                response.getResponseCode());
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
        assertThrows(IllegalArgumentException.class,
                () -> mBootstrappingGbaMe.calculateNafKey(nafId, mRand, null));
    }

    @Test
    public void testCalculateNafKeyThrowsIllegalStateException() {
        NafId nafId = new NafId(mRand);
        NafSessKey nafSessionKey = new NafSessKey();
        assertThrows(IllegalStateException.class,
                () -> mBootstrappingGbaMe.calculateNafKey(nafId, mRand, nafSessionKey));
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
    public void testRecalculateTmpiThrowsExceptionWhenAkaResponseIsNull() {
        BsfId bsfId = new BsfId(mRand);
        assertThrows(IllegalStateException.class,
                () -> mBootstrappingGbaMe.recalculateTmpi(mRand, bsfId));
    }

    @Test
    public void testGetPassword() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wU4VvWCKgU5XMSbagSDQzRr");
        IAutsAndResProvider provider = mBootstrappingGbaMe.calculateAuthAndRes(mRand, mAutn);
        String password = mBootstrappingGbaMe.getPassw(provider);
        assertEquals("3856f5822a", password);
    }

    @Test
    public void testGetPasswordException() {
        assertThrows(IllegalStateException.class, () -> mBootstrappingGbaMe.getPassw(null));
    }

    @Test
    public void testGetGbaType() {
        assertEquals(GbaType.GBA_ME, mBootstrappingGbaMe.getGbaType());
    }

    private DataStack2App getInitialResponse() {
        DataStack2App initialResponse = new DataStack2App();
        initialResponse.setStatusCode(401);
        initialResponse.setServer("BSF-Server");
        initialResponse.setWWWAuthenticate(
                "Digest challenge=\"Digest\", realm=\"bsf.test.3gpp.com\", "
                        + "algorithm=\"AKAv1-MD5\", qop=\"auth-int\", "
                        + "nonce=\"o94MbTY+MMNkpAePG/jVd24yOzbEbJERo98ObjI7p9U=\", "
                        + "opaque=\"5ccc069c403ebaf9f0171e9517f30e41\"");
        return initialResponse;
    }

    private DataStack2App getFinalResponse() {
        DataStack2App finalResponse = new DataStack2App();
        finalResponse.setStatusCode(200);
        finalResponse.setContentType("application/vnd.3gpp.bsf+xml");
        finalResponse.setServer("BSF-Server");
        finalResponse.setParseXmlEntity("<?xml version=\"1.0\" "
                + "encoding=\"UTF-8\"?><BootstrappingInfo "
                + "xmlns=\"uri:3gpp-gba-tmpi\"><btid>6KMHDBZ0fBjSvI9hD28hpw==@bsf.network"
                + ".com</btid><lifetime>2022-06-19T20:53:54Z</lifetime></BootstrappingInfo>");
        finalResponse.setWWWAuthInfo("rspauth=\"77c561ceb7ce6e38603a38d091ba47c3\", qop=auth-int,"
                + " cnonce=\"7bb8378533c116d9258972bd800a545c\", nc=00000001");
        return finalResponse;
    }
}
