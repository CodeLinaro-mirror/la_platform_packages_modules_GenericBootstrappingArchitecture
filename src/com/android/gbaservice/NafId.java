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

/**
 * This class is used to define the Network application function ID (BSF_ID) based on
 * NafFqdn and UaSecurityProtocolId.
 * NAF_ID will then be used to run some application specific protocol where the
 * authentication of messages will be based on those session keys generated during the mutual
 * authentication between UE and BSF.
 */
public class NafId {
    private final byte[] mNafId;
    private final String mNafIdHex;
    private final String mNafFqdn;
    private final UaSecurityProtocolId mUaSecurityProtocolId;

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

        this.mNafId = nafIdBin;
        this.mNafIdHex = FastHex.toStrLo(nafIdBin);
        this.mNafFqdn = nafFqdn;
        this.mUaSecurityProtocolId =
                UaSecurityProtocolId.createFrom5LastOctets(nafSecureProtocolId);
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

        this.mNafId = nafIdBin;
        this.mNafIdHex = FastHex.toStrLo(nafIdBin);
        this.mNafFqdn = new String(nafIdBin, 0, nafIdBin.length - UaSecurityProtocolId.LENGTH);
        this.mUaSecurityProtocolId = UaSecurityProtocolId.createFrom5LastOctets(nafIdBin);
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
        return mNafId;
    }

    /**
     * @return FQDN of NAF
     */
    public String getNafFqdn() {
        return mNafFqdn;
    }

    /**
     * @return Ua security protocol id
     */
    public UaSecurityProtocolId getUaSecurityProtocolId() {
        return mUaSecurityProtocolId;
    }

    @Override
    public String toString() {
        return "NafId [nafIdBin=" + Arrays.toString(mNafId) + ", nafIdBinHex=" + mNafIdHex
                + ", nafFqdn=" + mNafFqdn + ", uaSecurityProtocolId=" + mUaSecurityProtocolId + "]";
    }
}
