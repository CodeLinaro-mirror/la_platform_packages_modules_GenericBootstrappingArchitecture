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

package com.android.gbaservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.android.gbaservice.util.FastHex;

import org.junit.Test;

public class NafIdTest {
    String mNafFqdn = "xcap.ims.mnc861.mcc405.pub.3gppnetwork.org";
    byte[] mSecurityProtocol = new byte[] {1, 0, 0, 0, 2};
    UaSecurityProtocolId mUaSecurityProtocolId =
            UaSecurityProtocolId.createFrom5LastOctets(mSecurityProtocol);

    @Test
    public void testNafIdWithParams() {
        NafId nafId = new NafId(mNafFqdn, mSecurityProtocol);
        assertEquals(mNafFqdn, nafId.getNafFqdn());
        assertEquals("786361702e696d732e6d6e633836312e6d63633430352e7075622e336770706e6574776f726b2e6f72670100000002",
                FastHex.toStrLo(nafId.getNafIdBin()));
        assertEquals(mUaSecurityProtocolId, nafId.getUaSecurityProtocolId());
    }

    @Test
    public void testNafIdWithNafFqdnAsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    new NafId(null, mSecurityProtocol);
                });
    }

    @Test
    public void testNafIdWithSecurityProtocolAsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    new NafId(mNafFqdn, null);
                });
    }

    @Test
    public void testNafIdWithInvalidSecurityProtocol() {
        byte[] invalidProtocol = new byte[] {1, 0, 0, 0};
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    new NafId(mNafFqdn, invalidProtocol);
                });
    }

    @Test
    public void testNafIdThrowsExceptionForInvalidNafIdBin() {
        byte[] invalidLength = new byte[] {1, 0, 0, 0};
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    new NafId(invalidLength);
                });
    }
}
