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

import org.junit.Test;

public class QopTest {

    @Test
    public void testParseServerQopForAuth() {
        Qop qop = Qop.parseServerQop("auth");
        assertNotNull(qop);
        assertTrue(qop instanceof Qop);
        assertEquals("auth", qop.getName());
    }

    @Test
    public void testParseServerQopForAuthInt() {
        Qop qop = Qop.parseServerQop("auth-int");
        assertNotNull(qop);
        assertTrue(qop instanceof Qop);
        assertEquals("auth-int", qop.getName());
    }

    @Test
    public void testParseServerQopNotSpecified() {
        Qop qop = Qop.parseServerQop("");
        assertNotNull(qop);
        assertTrue(qop instanceof Qop);
        assertEquals("", qop.getName());
    }

    @Test
    public void testParseServerQopUnknown() {
        Qop qop = Qop.parseServerQop("unknownQop");
        assertNotNull(qop);
        assertTrue(qop instanceof Qop);
        assertEquals("", qop.getName());
    }

    @Test
    public void testParseServerQopWithMultipleInput() {
        Qop qop = Qop.parseServerQop("auth-int,auth");
        assertNotNull(qop);
        assertTrue(qop instanceof Qop);
        assertEquals("auth-int", qop.getName());
    }
}
