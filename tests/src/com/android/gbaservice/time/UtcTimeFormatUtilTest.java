/*
 * Copyright (C) 2022 The Android Open Source Project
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

package com.android.gbaservice.time;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UtcTimeFormatUtilTest {

    @Test
    public void testUtcTimeFormat() {
        String validTimeFormat = "2022-01-28T04:23:14Z";
        boolean isValidTimeFormat = UtcTimeFormatUtil.isUtcTimeFormat(validTimeFormat);
        assertTrue(isValidTimeFormat);
    }

    @Test
    public void testUtcTimeFormatWithEmptyValue() {
        boolean isValidTimeFormat = UtcTimeFormatUtil.isUtcTimeFormat("");
        assertFalse(isValidTimeFormat);
    }

    @Test
    public void testUtcTimeFormatFalseCase() {
        String invalidTimeFormat = "2022-01-2804:23:14";
        boolean isValidTimeFormat = UtcTimeFormatUtil.isUtcTimeFormat(invalidTimeFormat);
        assertFalse(isValidTimeFormat);
    }
}
