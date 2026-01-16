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

import org.junit.Test;

public class HmacSha256CalculatorTest {

    private final byte[] mParamKeyInByte = FastHex.toBytes("6236627ed06cef960777a6e7fd78eb87");

    private final byte[] mParamS = FastHex.toBytes("6dce51b1cc879427976a5131741c6e6e");

    private HmacSha256Calculator mHmacSha256Calculator;

    @Test
    public void testCalculate() {
        mHmacSha256Calculator = new HmacSha256Calculator(mParamKeyInByte, mParamS);
        byte[] res = mHmacSha256Calculator.calculate();
        String response = "1d4d0c0e29c8a12fd02632813d2823d4c779e091be2efe76db00bef3582f98fb";
        assertEquals(response, FastHex.toStrLo(res));
    }

    @Test
    public void testCalculateExceptionCaseForParamKeyInByte() {
        mHmacSha256Calculator = new HmacSha256Calculator(null, mParamS);
        assertThrows(IllegalStateException.class, () -> mHmacSha256Calculator.calculate());
    }

    @Test
    public void testCalculateExceptionCaseForParamS() {
        mHmacSha256Calculator = new HmacSha256Calculator(mParamKeyInByte, null);
        assertThrows(IllegalStateException.class, () -> mHmacSha256Calculator.calculate());
    }
}
