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

import android.util.Base64;

import org.junit.Test;

public class TmpiProviderTest {

    TmpiProvider mTmpiProvider = new TmpiProvider();

    @Test
    public void testCalculateTmpi() {
        byte[] kdfTmpi = "OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA".getBytes();
        byte[] res = new byte[24];
        System.arraycopy(kdfTmpi, 0, res, 0, 24);
        String result = Base64.encodeToString(res, Base64.DEFAULT) + "@tmpi.bsf.3gppnetwork.org";
        mTmpiProvider.calculateTmpi(kdfTmpi);
        assertEquals(result, mTmpiProvider.getTmpiValue());
    }
}
