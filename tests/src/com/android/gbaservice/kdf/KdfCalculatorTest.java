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

package com.android.gbaservice.kdf;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.android.gbaservice.util.FastHex;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;

@RunWith(JUnit4.class)
public class KdfCalculatorTest {

    private static final String STR_GBA_ME = "gba-me";

    private final byte[] mCk = FastHex.toBytes("6236627ed06cef960777a6e7fd78eb87");

    private final byte[] mIk = FastHex.toBytes("6dce51b1cc879427976a5131741c6e6e");

    private final byte[] mRand = FastHex.toBytes("ead2a0ef85de7a87ecc2a2facb735cf0");

    private final byte[] mNafIdByte =
            FastHex.toBytes("6e6166312e6f70657261746f722e636f6d0000000000");

    @Mock
    private KdfParamFc mKdfParamFc;

    private KdfParamPair mPair0;

    private KdfParamPair mPair1;

    private KdfParamPair mPair2;

    private KdfParamPair mPair3;

    @Mock
    private KdfCalculator mKdfCalculator;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        mKdfCalculator = new KdfCalculator();
        mKdfParamFc = KdfParamFc.getDefaultFc();
        mPair0 = KdfParamPair.create(STR_GBA_ME);
        mPair1 = KdfParamPair.create(mRand);
        String impi = "405861091690343@ims.mnc861.mcc405.3gppnetwork.org";
        mPair2 = KdfParamPair.create(impi);
        mPair3 = KdfParamPair.create(mNafIdByte);
    }

    @Test
    public void testCalculateKdf() {
        byte[] res = mKdfCalculator.calculateKdf(mCk, mIk, mKdfParamFc, mPair0, mPair1, mPair2,
                mPair3);
        String successResponse =
                "d53e0fc982b594296101dfd7fd4779f9fda9b25af1f3363fa33d864479162bc3";
        assertEquals(successResponse, FastHex.toStrLo(res));
    }

    @Test
    public void testCalculateKdfException() {
        assertThrows(IllegalArgumentException.class,
                () -> mKdfCalculator.calculateKdf(mCk, mIk, null, mPair0, mPair1, mPair2, mPair3));
    }

    @Test
    public void testKdfParamExceptionForString() {
        assertThrows(IllegalArgumentException.class, () -> KdfParamPair.create((String) null));
    }

    @Test
    public void testKdfParamExceptionForByte() {
        assertThrows(IllegalArgumentException.class, () -> KdfParamPair.create((byte[]) null));
    }

}
