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

package com.android.gbaservice.telephony;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.TelephonyManager;

import androidx.test.core.app.ApplicationProvider;

import com.android.gbaservice.util.FastHex;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class TelephonyManagerGbaMeTest {
    private TelephonyManagerGbaMe mTelephonyManagerGbaMe;

    final byte[] mAutn = FastHex.toBytes("395CC49B6A7A0000764D8343346B5EA0");

    final byte[] mRand = FastHex.toBytes("3856F5822A901AD0C3758C13B4D6E718");

    @Mock
    private Context mContext;

    @Mock
    private TelephonyManager mTelephonyManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(TelephonyManager.class)).thenReturn(mTelephonyManager);
        when(mTelephonyManager.createForSubscriptionId(anyInt())).thenReturn(mTelephonyManager);
        mTelephonyManagerGbaMe = new TelephonyManagerGbaMe(mContext, 1);
    }

    @Test
    public void testCalculateAkaResponseIccAuthSuccess() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjOanPBoNzw1BDgSUJizMGcjnGwuYAiH0QFEMeQ7jlWdm772shqborI5tgA");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNotNull(akaResponse);
        assertEquals("ce6a73c1a0dcf0d4", FastHex.toStrLo(akaResponse.getRes()));
        assertEquals("e0494262ccc19c8e71b0b980221f4405", FastHex.toStrLo(akaResponse.getCk()));
        assertEquals("c790ee3956766efbdac86a6e8ac8e6d8", FastHex.toStrLo(akaResponse.getIk()));
        assertNull(akaResponse.getAuts());
        assertFalse(akaResponse.getAutsOnly());
    }

    @Test
    public void testCalculateAkaResponseNullForIccAuth() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn(null);

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNull(akaResponse);
    }

    @Test
    public void testCalculateAkaResponseReturnNull() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("AkaResponse_Null");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNull(akaResponse);
    }

    @Test
    public void testCalculateAkaResponse_invalidResponse() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2w==");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNull(akaResponse);
    }

    @Test
    public void testCalculateAkaResponse_invalidRes() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wojRWeJIw==");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNull(akaResponse);
    }

    @Test
    public void testCalculateAkaResponse_noCkValue() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjxk3gehbSTeA==");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNull(akaResponse);
    }

    @Test
    public void testCalculateAkaResponse_invalidCk() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjxk3gehbSTeAg=");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNull(akaResponse);
    }

    @Test
    public void testCalculateAkaResponse_noIkValue() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjxk3gehbSTeAjxk3gehbSTeA==");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNull(akaResponse);
    }

    @Test
    public void testCalculateAkaResponse_invalidIk() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wjxk3gehbSTeAjxk3gehbSTeAhFZQ==");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNull(akaResponse);
    }

    @Test
    public void testCalculateAkaResponseIccAuthFailure() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("3A5eF6dD/Feryr0I6f7aSQ==");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNotNull(akaResponse);
        assertNull(akaResponse.getRes());
        assertNull(akaResponse.getCk());
        assertNull(akaResponse.getIk());
        assertEquals("5e17a743fc57abcabd08e9feda49", FastHex.toStrLo(akaResponse.getAuts()));
        assertTrue(akaResponse.getAutsOnly());
    }

    @Test
    public void testCalculateAkaResponseIccAuthFailure_invalidAuts() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("3AteF6dD/Feryr0I6Q==");

        AkaResponse akaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(mRand, mAutn);

        assertNull(akaResponse);
    }
}
