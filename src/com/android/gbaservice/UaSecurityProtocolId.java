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
import java.util.HashMap;
import java.util.Map;

public class UaSecurityProtocolId {
    public static final int LENGTH = 5;
    private final byte[] mFIVE_OCTECTS;
    private final String mFIVE_OCTECTS_HEX;

    public enum OrganizationOctet {
            OO_DEFAULT_UNSPECIFIED(0x00),
            OO_3GPP(0x01), OO_3GPP2(0x02),
            OO_OPEN_MOBILE_ALIANCE(0x03),
            OO_GSMA(0x04),
            /*
             * new organisations can be specified here
             */
            OO_PRIVATE_RANGE(0xff);

        private static final Map<Byte, OrganizationOctet> MAP = new HashMap<>();
        static {
            for (OrganizationOctet item : OrganizationOctet.values()) {
                MAP.put(item.getValue(), item);
            }
        }

        private final byte value;

        /**
         * @param value - value of octet
         */
        OrganizationOctet(final int value) {
            this.value = (byte) value;
        }

        /**
         * @return value of octet
         */
        public byte getValue() {
            return value;
        }

        /**
         * @return true if it belongs to organization
         */
        public boolean isOrganizationSpecific() {
            final boolean result = value >= 0x01 && value <= 0xfe;
            return result;
        }

        /**
         * @param value - value of octet
         * @return object representation
         */
        public static OrganizationOctet getByValue(final byte value) {
            return MAP.get(value);
        }

    }

    public enum UaSecurityProtocol {
        UASP_3GPP_33221(OrganizationOctet.OO_3GPP, 0x00, 0x00, 0x00, 0x00),
        UASP_3GPP_33246(OrganizationOctet.OO_3GPP, 0x00, 0x00, 0x00, 0x01),
        UASP_3GPP_24109(OrganizationOctet.OO_3GPP, 0x00, 0x00, 0x00, 0x02),
        UASP_3GPP_26237_HTTP(OrganizationOctet.OO_3GPP, 0x00, 0x00, 0x00, 0x03),
        UASP_3GPP_26237_SIP(OrganizationOctet.OO_3GPP, 0x00, 0x00, 0x00, 0x04),
        UASP_3GPP_33224(OrganizationOctet.OO_3GPP, 0x00, 0x00, 0x00, 0x05),
        UASP_3GPP_33328(OrganizationOctet.OO_3GPP, 0x00, 0x00, 0x00, 0x06),
        UASP_3GPP_TMPI_GEN(OrganizationOctet.OO_3GPP, 0x00, 0x00, 0x01, 0x00),
        /*
         * new identifiers can be specified here (0x01, 0x00, 0x01, yy, zz)
         * where "yy, zz" is the protection mechanism CipherSuite code
         */
        UASP_3GPP_TLS_RSA_WITH_3DES_EDE_CBC_SHA(OrganizationOctet.OO_3GPP, 0x00, 0x01, 0x00, 0x0a);

        private final OrganizationOctet organizationOctet;

        private final byte b2;

        private final byte b3;

        private final byte b4;

        private final byte b5;

        /**
         * @param organizationOctet - organization octet
         * @param b2 - second octet
         * @param b3 - third octet
         * @param b4 - fourth octet
         * @param b5 - fifth octet
         */
        UaSecurityProtocol(final OrganizationOctet organizationOctet, final int b2,
                final int b3, final int b4, final int b5) {
            this.organizationOctet = organizationOctet;
            this.b2 = (byte) b2;
            this.b3 = (byte) b3;
            this.b4 = (byte) b4;
            this.b5 = (byte) b5;
        }

        /**
         * @return organization octet
         */
        public OrganizationOctet getOrganizationOctet() {
            return organizationOctet;
        }

        /**
         * @return second octet
         */
        public byte getB2() {
            return b2;
        }

        /**
         * @return third octet
         */
        public byte getB3() {
            return b3;
        }

        /**
         * @return fourth octet
         */
        public byte getB4() {
            return b4;
        }

        /**
         * @return fifth octet
         */
        public byte getB5() {
            return b5;
        }

        /**
         * @return all five octets
         */
        public byte[] getFiveOctetRepresentation() {
            final byte[] result = new byte[5];
            result[0] = organizationOctet.getValue();
            result[1] = b2;
            result[2] = b3;
            result[3] = b4;
            result[4] = b5;
            return result;
        }

        /**
         * It searches Ua security protocolId by five octets
         *
         * @param fiveOctets - all five octets
         * @return an instance of Ua security protocolId
         */
        public static UaSecurityProtocol getByOctets(final byte[] fiveOctets) {
            for (UaSecurityProtocol item : UaSecurityProtocol.values()) {
                if (Arrays.equals(fiveOctets, item.getFiveOctetRepresentation())) {
                    return item;
                }
            }
            return null;
        }

    }

    /**
     * @param fiveOctets - all five octets
     */
    private UaSecurityProtocolId(byte[] fiveOctets) {
        super();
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
     * @return organization octet
     */
    public OrganizationOctet getOrganization() {
        final byte organizationOctetValue = mFIVE_OCTECTS[0];
        final OrganizationOctet organizationOctet = OrganizationOctet
                .getByValue(organizationOctetValue);
        return organizationOctet;
    }

    /**
     * @return an instance of Ua security protocolId
     */
    public UaSecurityProtocol getUaSecurityProtocolEnumValue() {
        final UaSecurityProtocol result = UaSecurityProtocol.getByOctets(mFIVE_OCTECTS);
        return result;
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
