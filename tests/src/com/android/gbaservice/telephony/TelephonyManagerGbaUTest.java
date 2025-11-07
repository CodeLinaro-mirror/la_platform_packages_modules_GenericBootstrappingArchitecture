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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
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

public class TelephonyManagerGbaUTest {
    private TelephonyManagerGbaU mTelephonyManagerGbaU;

    final byte[] mAutn = FastHex.toBytes("395CC49B6A7A0000764D8343346B5EA0");

    final byte[] mRand = FastHex.toBytes("3856F5822A901AD0C3758C13B4D6E718");

    @Mock private Context mContext;

    @Mock private TelephonyManager mTelephonyManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(TelephonyManager.class)).thenReturn(mTelephonyManager);
        when(mTelephonyManager.createForSubscriptionId(anyInt())).thenReturn(mTelephonyManager);
        mTelephonyManagerGbaU = new TelephonyManagerGbaU(mContext, 1);
    }

    @Test
    public void testCalculateGbaBootstrappingResponseIccAuthSuccess() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wU4VvWCKgU5XMSbagSDQzRr");

        IAutsAndResProvider gbaBootstrappingResponse =
                mTelephonyManagerGbaU.calculateGbaBootstrappingResponse(mRand, mAutn);

        assertNotNull(gbaBootstrappingResponse);
        assertEquals("3856f5822a", FastHex.toStrLo(gbaBootstrappingResponse.getRes()));
        assertNull(gbaBootstrappingResponse.getAuts());
    }

    @Test
    public void testCalculateNafExternalKeyIccAuthSuccess() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wo4VvWCKpAa0MN1");

        byte[] keyKsNaf = mTelephonyManagerGbaU.calculateNafExternalKey(mRand);

        assertEquals("3856f5822a901ad0c375", FastHex.toStrLo(keyKsNaf));
    }

    @Test
    public void testCalculateAkaResponseIccAuthSuccess_noResValue() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2w==");

        IAutsAndResProvider gbaBootstrappingResponse =
                mTelephonyManagerGbaU.calculateGbaBootstrappingResponse(mRand, mAutn);

        assertNull(gbaBootstrappingResponse);
    }

    @Test
    public void testCalculateAkaResponseIccAuthSuccess_invalidRes() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("2wojRWeJIw==");

        IAutsAndResProvider gbaBootstrappingResponse =
                mTelephonyManagerGbaU.calculateGbaBootstrappingResponse(mRand, mAutn);

        assertNull(gbaBootstrappingResponse);
    }

    @Test
    public void testCalculateGbaBootstrappingResponseIccAuthFailure() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("3A44VvWCKpAa0MN1GtDDdQ==");

        IAutsAndResProvider gbaBootstrappingResponse =
                mTelephonyManagerGbaU.calculateGbaBootstrappingResponse(mRand, mAutn);

        assertNotNull(gbaBootstrappingResponse);
        assertEquals(
                "3856f5822a901ad0c3751ad0c375",
                FastHex.toStrLo(gbaBootstrappingResponse.getAuts()));
        assertNull(gbaBootstrappingResponse.getRes());
    }

    @Test
    public void testCalculateGbaBootstrappingResponse_invalidAuts() {
        when(mTelephonyManager.getIccAuthentication(anyInt(), anyInt(), anyString()))
                .thenReturn("3Ak4VvWCKpAa0MM=");

        IAutsAndResProvider gbaBootstrappingResponse =
                mTelephonyManagerGbaU.calculateGbaBootstrappingResponse(mRand, mAutn);

        assertNull(gbaBootstrappingResponse);
    }
}
