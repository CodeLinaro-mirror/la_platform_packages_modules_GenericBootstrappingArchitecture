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

import org.junit.Before;
import org.junit.Test;

public class GbaBootstrappingRespImplTest {
    private final byte[] mAuts = new byte[]{
            101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112
    };

    private final byte[] mRes = new byte[]{
            101, 102, 103, 104, 105, 106, 109, 110, 111, 112, 113, 114
    };

    private GbaBootstrappingRespImpl mGbaBootstrappingRespImpl;

    @Before
    public void setUp() {
        mGbaBootstrappingRespImpl = new GbaBootstrappingRespImpl(mAuts, mRes);
    }

    @Test
    public void testGetAuts() {
        assertEquals(mAuts, mGbaBootstrappingRespImpl.getAuts());
    }

    @Test
    public void testGetRes() {
        assertEquals(mRes, mGbaBootstrappingRespImpl.getRes());
    }
}
