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

import java.util.Arrays;

/**
 * This class is used to define the Bootstrapping Server Function ID (BSF_ID) based on
 * BsfFullDnsName and UaSecurityProtocolId.
 * BSF_ID will then be used for authentication between BSF and UE using AKA protocol.
 */
public class BsfId {
    private final byte[] mBsfIdInByte;
    private final String mBsfIdHex;
    private final String mBsfFullDnsName;
    private final UaSecurityProtocolId mUaSecurityProtocolId;

    /**
     * @param bsfFullDnsName full DNS name of BSF server
     * @param uaSecurityProtocolId Ua security protocol id
     */
    public BsfId(final String bsfFullDnsName, final UaSecurityProtocolId uaSecurityProtocolId) {
        if (bsfFullDnsName == null) {
            throw new IllegalArgumentException(
                    "The input parameter bsfFullDnsName must be not null.");
        }
        if (uaSecurityProtocolId == null) {
            throw new IllegalArgumentException(
                    "The input parameter uaSecurityProtocolId must be not null.");
        }

        this.mBsfFullDnsName = bsfFullDnsName;
        this.mUaSecurityProtocolId = uaSecurityProtocolId;

        final byte[] bsfIdBin = createBsfIdBin(bsfFullDnsName, uaSecurityProtocolId);

        this.mBsfIdInByte = bsfIdBin;
        this.mBsfIdHex = FastHex.toStrLo(bsfIdBin);
    }

    /**
     * @param bsfIdBin BSF_ID as a byte array
     */
    public BsfId(final byte[] bsfIdBin) {
        super();
        if (bsfIdBin == null) {
            throw new IllegalArgumentException("The input parameter must be not null.");
        }
        if (bsfIdBin.length <= UaSecurityProtocolId.LENGTH) {
            throw new IllegalArgumentException(
                    "The length of input parameter must be greater than 5. cerLen="
                    + bsfIdBin.length);
        }

        this.mBsfIdInByte = bsfIdBin;
        this.mBsfIdHex = FastHex.toStrLo(bsfIdBin);
        this.mBsfFullDnsName = new String(bsfIdBin, 0,
                bsfIdBin.length - UaSecurityProtocolId.LENGTH);
        this.mUaSecurityProtocolId = UaSecurityProtocolId.createFrom5LastOctets(bsfIdBin);
    }

    /**
     * @param bsfFullDnsName full DNS name of BSF server
     * @param uaSecurityProtocolId Ua security protocol id
     * @return BSF_ID as a byte array
     */
    private byte[] createBsfIdBin(final String bsfFullDnsName,
            final UaSecurityProtocolId uaSecurityProtocolId) {

        final KdfParamUtf8Encoder utf8Encoder = new KdfParamUtf8Encoder();

        final byte[] bsfFullDnsNameBytes = utf8Encoder.getUtf8Bytes(bsfFullDnsName);

        final byte[] fiveOctets = uaSecurityProtocolId.getFiveOctets();

        final ByteArrayWriter byteArrayWriter = new ByteArrayWriter(bsfFullDnsNameBytes.length
                + fiveOctets.length);
        byteArrayWriter.write(bsfFullDnsNameBytes);
        byteArrayWriter.write(fiveOctets);

        final byte[] bsfIdBin = byteArrayWriter.getResult();
        return bsfIdBin;
    }

    /**
     * @return BSF_ID as a byte array
     */
    public byte[] getBsfIdBin() {
        return mBsfIdInByte;
    }

    /**
     * @return full DNS name of BSF server
     */
    public String getBsfFullDnsName() {
        return mBsfFullDnsName;
    }

    @Override
    public String toString() {
        return "BsfId [bsfIdBin=" + Arrays.toString(mBsfIdInByte) + ", bsfIdBinHex=" + mBsfIdHex
                + ", bsfFullDnsName=" + mBsfFullDnsName + ", uaSecurityProtocolId="
                + mUaSecurityProtocolId + "]";
    }
}
