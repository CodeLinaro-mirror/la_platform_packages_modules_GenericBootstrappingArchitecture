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

package com.android.gbaservice;

import com.android.gbaservice.util.FastHex;

import java.util.Arrays;

public class UaSecurityProtocolId {
    public static final int LENGTH = 5;
    private final byte[] mFIVE_OCTECTS;
    private final String mFIVE_OCTECTS_HEX;

    /**
     * @param fiveOctets - all five octets
     */
    private UaSecurityProtocolId(byte[] fiveOctets) {
        if (fiveOctets == null) {
            throw new IllegalArgumentException("The input parameter must be not null.");
        }
        if (fiveOctets.length != LENGTH) {
            throw new IllegalArgumentException("The length of input parameter must be 5. cerLen="
                    + fiveOctets.length);
        }
        this.mFIVE_OCTECTS = fiveOctets;
        this.mFIVE_OCTECTS_HEX = FastHex.toStrLo(fiveOctets);
    }

    /**
     * @return all five octets
     */
    public byte[] getFiveOctets() {
        return mFIVE_OCTECTS;
    }

    /**
     * It extracts Ua security protocol id from NAF_ID or BSF_ID
     *
     * @param binNafOrBsfId - NAF_ID or BSF_ID
     * @return an instance of Ua security protocolId
     */
    public static UaSecurityProtocolId createFrom5LastOctets(final byte[] binNafOrBsfId) {
        final byte[] fiveOctets = new byte[LENGTH];

        System.arraycopy(binNafOrBsfId, binNafOrBsfId.length - LENGTH, fiveOctets, 0, LENGTH);

        final UaSecurityProtocolId uaSecurityProtocolId = new UaSecurityProtocolId(fiveOctets);
        return uaSecurityProtocolId;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Arrays.hashCode(mFIVE_OCTECTS);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        UaSecurityProtocolId other = (UaSecurityProtocolId) obj;
        return Arrays.equals(mFIVE_OCTECTS, other.mFIVE_OCTECTS);
    }

    @Override
    public String toString() {
        return "UaSecurityProtocolId [fiveOctets=" + Arrays.toString(mFIVE_OCTECTS)
                + ", fiveOctetsHex=" + mFIVE_OCTECTS_HEX + "]";
    }
}
