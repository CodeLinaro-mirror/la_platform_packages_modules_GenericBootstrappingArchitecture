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

package com.android.gbaservice.bootstrapping;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Before;
import org.junit.Test;

public class DefaultNcGeneratorTest {

    INcGenerator mDefaultNcGenerator;

    @Before
    public void setUp() {
        mDefaultNcGenerator = new DefaultNcGenerator();
    }

    @Test
    public void testGetNextNcWithoutParameter() {
        String nextNc = mDefaultNcGenerator.getNextNc();
        assertEquals("00000001", nextNc);
    }

    @Test
    public void testGetNextNcWithParameter() {
        String currentNc = "00000002";
        String nextNc = mDefaultNcGenerator.getNextNc(currentNc);
        assertEquals("00000003", nextNc);
    }

    @Test
    public void testGetNextNcThrowsException() {
        String invalidNc = "0123456879abcdefghi";
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    mDefaultNcGenerator.getNextNc(invalidNc);
                });
    }
}
