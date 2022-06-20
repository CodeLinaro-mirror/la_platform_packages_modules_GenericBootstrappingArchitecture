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

import com.android.gbaservice.kdf.ByteArrayWriter;
import com.android.gbaservice.kdf.KdfParamUtf8Encoder;
import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.util.GbaLog;

import java.util.Arrays;

public class NafId {
    private final byte[] mNAFID;
    private final String mNAFID_HEX;
    private final String mNAF_FQDN;
    private final UaSecurityProtocolId uaSecurityProtocolId;


    /**
     * @param nafFqdn FQDN of NAF
     * @param nafSecureProtocolId Ua security protocol id
     */
    public NafId(final String nafFqdn, final byte[] nafSecureProtocolId) {
        super();

        if (nafFqdn == null) {
            throw new IllegalArgumentException("The parameter nafFqdn must be not null.");
        }

        if (nafSecureProtocolId == null) {
            throw new IllegalArgumentException(
                    "The parameter nafSecureProtocolId must be not null.");
        }
        if (nafSecureProtocolId.length != UaSecurityProtocolId.LENGTH) {
            throw new IllegalArgumentException(
                    "The length of the parameter nafSecureProtocolId must be equal to 5. CerLen="
                            + nafSecureProtocolId.length);
        }

        final byte[] nafIdBin = createNafIdBin(nafFqdn, nafSecureProtocolId);

        this.mNAFID = nafIdBin;
        this.mNAFID_HEX = FastHex.toStrLo(nafIdBin);
        this.mNAF_FQDN = nafFqdn;
        this.uaSecurityProtocolId = UaSecurityProtocolId.createFrom5LastOctets(nafSecureProtocolId);
    }

    /**
     * @param nafIdBin NAF_ID as a byte array
     */
    public NafId(final byte[] nafIdBin) {
        super();
        if (nafIdBin == null) {
            throw new IllegalArgumentException("The input parameter must be not null.");
        }
        if (nafIdBin.length <= UaSecurityProtocolId.LENGTH) {
            throw new IllegalArgumentException(
                    "The length of input parameter must be greater than 5. cerLen="
                            + nafIdBin.length);
        }

        this.mNAFID = nafIdBin;
        this.mNAFID_HEX = FastHex.toStrLo(nafIdBin);
        this.mNAF_FQDN = new String(nafIdBin, 0, nafIdBin.length - UaSecurityProtocolId.LENGTH);
        this.uaSecurityProtocolId = UaSecurityProtocolId.createFrom5LastOctets(nafIdBin);
    }

    /**
     * @param nafFqdn FQDN of NAF
     * @param nafSecureProtocolId Ua security protocol id
     * @return NAF_ID as a byte array
     */
    private byte[] createNafIdBin(final String nafFqdn, final byte[] nafSecureProtocolId) {

        final KdfParamUtf8Encoder utf8Encoder = new KdfParamUtf8Encoder();

        final byte[] nafFqdnBytes = utf8Encoder.getUtf8Bytes(nafFqdn);

        GbaLog.d("GBA", "CreateNafIdBin:FQDN to calculate response is nafFqdn= " + nafFqdn);

        final ByteArrayWriter byteArrayWriter = new ByteArrayWriter(nafFqdnBytes.length
                + UaSecurityProtocolId.LENGTH);

        byteArrayWriter.write(nafFqdnBytes);
        byteArrayWriter.write(nafSecureProtocolId);

        final byte[] nafIdBin = byteArrayWriter.getResult();
        return nafIdBin;
    }

    /**
     * @return NAF_ID as a byte array
     */
    public byte[] getNafIdBin() {
        return mNAFID;
    }

    /**
     * @return FQDN of NAF
     */
    public String getNafFqdn() {
        return mNAF_FQDN;
    }

    /**
     * @return Ua security protocol id
     */
    public UaSecurityProtocolId getUaSecurityProtocolId() {
        return uaSecurityProtocolId;
    }

    @Override
    public String toString() {
        return "NafId [nafIdBin=" + Arrays.toString(mNAFID) + ", nafIdBinHex=" + mNAFID_HEX
                + ", nafFqdn=" + mNAF_FQDN + ", uaSecurityProtocolId=" + uaSecurityProtocolId + "]";
    }
}
