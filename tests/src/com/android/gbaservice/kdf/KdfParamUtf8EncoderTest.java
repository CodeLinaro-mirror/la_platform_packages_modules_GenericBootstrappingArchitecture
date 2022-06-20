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

import com.android.gbaservice.util.FastHex;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.MockitoAnnotations;

import java.io.IOException;

@RunWith(JUnit4.class)
public class KdfParamUtf8EncoderTest {

    private static final String STR = "gba-me";

    private KdfParamUtf8Encoder mUtf8Encoder;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        mUtf8Encoder = new KdfParamUtf8Encoder();
    }

    @Test
    public void testGetUtf8Bytes() {
        byte[] result = mUtf8Encoder.getUtf8Bytes(STR);
        String successUTF8Bytes = "6762612d6d65";
        Assert.assertEquals(successUTF8Bytes, FastHex.toStrLo(result));
    }
}
