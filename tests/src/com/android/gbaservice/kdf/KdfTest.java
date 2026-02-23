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

import com.android.gbaservice.BsfId;
import com.android.gbaservice.NafId;
import com.android.gbaservice.util.FastHex;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.MockitoAnnotations;

import java.io.IOException;

@RunWith(JUnit4.class)
public class KdfTest {

    private final byte[] mCk = FastHex.toBytes("6236627ed06cef960777a6e7fd78eb87");

    private final byte[] mIk = FastHex.toBytes("6dce51b1cc879427976a5131741c6e6e");

    private final byte[] mRand = FastHex.toBytes("ead2a0ef85de7a87ecc2a2facb735cf0");

    private final String mImpi = "405861091690343@ims.mnc861.mcc405.3gppnetwork.org";

    private final byte[] mNafIdByte = FastHex.toBytes(
            "6e6166312e6f70657261746f722e636f6d0000000000");

    private final byte[] mBsfIdByte = FastHex.toBytes(
            "6273662e696d732e6d6e633836312e6d63633430352e7075622e336770706e6574776f726"
            + "b2e6f72670000000000");

    private Kdf mKdf;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        mKdf = new Kdf();
    }

    @Test
    public void testCalculateKsNaf() {
        byte[] res = mKdf.calculateKsNaf(mCk, mIk, mRand, mImpi, new NafId(mNafIdByte));
        String successResponseksNaf =
                "d53e0fc982b594296101dfd7fd4779f9fda9b25af1f3363fa33d864479162bc3";
        Assert.assertEquals(successResponseksNaf, FastHex.toStrLo(res));
    }

    @Test
    public void testCalculateTmpi() {
        byte[] res = mKdf.calculateTmpi(mCk, mIk, mRand, mImpi, new BsfId(mBsfIdByte));
        String successResponseTmpi =
                "86aba8a8ea46ca2215534662d6ac1bbf1e27ce5db1f7effb70af46a05d08059b";
        Assert.assertEquals(successResponseTmpi, FastHex.toStrLo(res));
    }
}
