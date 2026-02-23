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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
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

public class TelephonyManagerGbaTest {
    private TelephonyManagerGba mTelephonyManagerGba;

    private final String mDummyImpi = "405861@ims.mnc861.mcc405.3gppnetwork.org";

    final byte[] mDummyByte1 = FastHex.toBytes("Authentication");

    final byte[] mDummyByte2 = FastHex.toBytes("Concatinations");

    final String mDummyHex = "9fefdfefcaefef";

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
        mTelephonyManagerGba = new TelephonyManagerGba(mContext, 1);
    }

    @Test
    public void testGetImei() {
        String dummyImei = "IMEI";
        when(mTelephonyManager.getImei(anyInt())).thenReturn(dummyImei);
        String imei = mTelephonyManagerGba.getImei();
        assertEquals(dummyImei, imei);
    }

    @Test
    public void testGetImpi() {
        when(mTelephonyManager.getImsPrivateUserIdentity()).thenReturn(mDummyImpi);
        String impi = mTelephonyManagerGba.getImpi(true);
        assertEquals(mDummyImpi, impi);
    }

    @Test
    public void testGetImpiWhenIsimReturnsEmptyPrivateUid() {
        String dummyMccMnc = "405861";
        when(mTelephonyManager.getSimOperator()).thenReturn(dummyMccMnc);
        when(mTelephonyManager.getSubscriberId()).thenReturn(dummyMccMnc);
        when(mTelephonyManager.getImsPrivateUserIdentity()).thenReturn("");
        String impi = mTelephonyManagerGba.getImpi(true);
        assertEquals(mDummyImpi, impi);
    }

    @Test
    public void testGetImpiWhenIsimThrowsException() {
        String dummyMccMnc = "405861";
        when(mTelephonyManager.getImsPrivateUserIdentity()).thenThrow(new RuntimeException());
        when(mTelephonyManager.getSimOperator()).thenReturn(dummyMccMnc);
        when(mTelephonyManager.getSubscriberId()).thenReturn(dummyMccMnc);
        String impi = mTelephonyManagerGba.getImpi(true);
        assertEquals(mDummyImpi, impi);
    }

    @Test
    public void testGetImpiWhenIsimIsFalse() {
        String dummyMccMnc = "405861";
        when(mTelephonyManager.getSimOperator()).thenReturn(dummyMccMnc);
        when(mTelephonyManager.getSubscriberId()).thenReturn(dummyMccMnc);
        String impi = mTelephonyManagerGba.getImpi(false);
        assertEquals(mDummyImpi, impi);
    }

    @Test
    public void testGetImpiWithMccMnc() {
        String dummyMccMnc = "405861";
        when(mTelephonyManager.getSimOperator()).thenReturn(dummyMccMnc);
        when(mTelephonyManager.getSubscriberId()).thenReturn(dummyMccMnc);
        String impi = mTelephonyManagerGba.getImpi(true);
        assertEquals(mDummyImpi, impi);
    }

    @Test
    public void testGetImpiWithNullMccMnc() {
        String impi = mTelephonyManagerGba.getImpi(true);
        assertNull(impi);
    }

    @Test
    public void testGetNetworkOperator() {
        when(mTelephonyManager.getNetworkOperator()).thenReturn("JIO");
        String networkOperator = mTelephonyManagerGba.getNetworkOperator();
        assertEquals("JIO", networkOperator);
    }

    @Test
    public void testMakeHex() {
        String makeHex = mTelephonyManagerGba.makeHex(mDummyByte1);
        assertEquals(mDummyHex, makeHex);
    }

    @Test
    public void testMakeHexNull() {
        String makeHex = mTelephonyManagerGba.makeHex(null);
        assertNull(makeHex);
    }

    @Test
    public void testParseHexChar() {
        int parseHexChar = mTelephonyManagerGba.parseHex('C');
        assertEquals(12, parseHexChar);
    }

    @Test
    public void testParseHexCharException() {
        assertThrows(NumberFormatException.class, () -> mTelephonyManagerGba.parseHex('G'));
    }

    @Test
    public void testParseHex() {
        byte[] parseHex = mTelephonyManagerGba.parseHex(mDummyHex);
        assertEquals("079fefdfefcaefef", FastHex.toStrLo(parseHex));
    }

    @Test
    public void testParseHexExceptionWithNull() {
        byte[] parseHex = mTelephonyManagerGba.parseHex(null);
        assertEquals("", FastHex.toStrLo(parseHex));
    }

    @Test
    public void testParseHexException() {
        String oddLengthString = "9fefdfefcaefe";
        assertThrows(NumberFormatException.class,
                () -> mTelephonyManagerGba.parseHex(oddLengthString));
    }

    @Test
    public void testConcatHex() {
        byte[] concatHex = mTelephonyManagerGba.concatHex(mDummyByte1, mDummyByte2);
        assertEquals("9fefdfefcaefefbffc9fef9fefef", FastHex.toStrLo(concatHex));
    }

    @Test
    public void testSubBytes() {
        byte[] subBytes = mTelephonyManagerGba.subBytes(mDummyByte1, 0, 4);
        assertEquals("9fefdfef", FastHex.toStrLo(subBytes));
    }

    @Test
    public void testSubBytesWithInvalidSize() {
        byte[] subBytes = mTelephonyManagerGba.subBytes(mDummyByte1, 0, -1);
        assertEquals("", FastHex.toStrLo(subBytes));
    }

    @Test
    public void testSubBytesWithInvalidByteLength() {
        byte[] subBytes = mTelephonyManagerGba.subBytes(mDummyByte1, 5, 10);
        assertEquals("", FastHex.toStrLo(subBytes));
    }

    @Test
    public void testSubBytesWithNullBytes() {
        byte[] subBytes = mTelephonyManagerGba.subBytes(null, 0, 4);
        assertEquals("", FastHex.toStrLo(subBytes));
    }
}
