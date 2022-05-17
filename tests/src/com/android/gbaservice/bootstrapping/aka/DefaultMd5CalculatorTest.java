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

package com.android.gbaservice.bootstrapping.aka;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.security.NoSuchAlgorithmException;

public class DefaultMd5CalculatorTest {

    IMd5Calculator mDefaultMd5Calculator;

    String mCalculateMd5HexStr = "5a0c072a6a5ee92c64a63304600e43ef";

    @Before
    public void setUp() throws NoSuchAlgorithmException {
        mDefaultMd5Calculator = new DefaultMd5Calculator();
    }

    @Test
    public void testCalculateParameterString() {
        String calculateMd5 = "CalculatingDiges";
        Md5Result calculate = mDefaultMd5Calculator.calculate(calculateMd5);
        assertNotNull(calculate);
        assertTrue(calculate instanceof Md5Result);
        assertEquals(mCalculateMd5HexStr, calculate.getHexRepresentation());
    }

    @Test
    public void testCalculateParameterBytes() {
        byte[] calculateMd5 = "CalculatingDiges".getBytes();
        Md5Result calculate = mDefaultMd5Calculator.calculate(calculateMd5);
        assertNotNull(calculate);
        assertTrue(calculate instanceof Md5Result);
        assertEquals(mCalculateMd5HexStr, calculate.getHexRepresentation());
    }
}
