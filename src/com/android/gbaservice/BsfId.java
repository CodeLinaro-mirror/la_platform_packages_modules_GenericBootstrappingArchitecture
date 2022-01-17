package com.android.gbaservice;

import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.kdf.ByteArrayWriter;
import com.android.gbaservice.kdf.IKdfParamUtf8Encoder;
import com.android.gbaservice.kdf.KdfParamUtf8EncoderStandardImpl;

import java.util.Arrays;

public class BsfId {
    private final byte[] mBsfIdInByte;
    private final String mBsfIdHex;
    private final String mBsfFullDnsName;
    private final UaSecurityProtocolId uaSecurityProtocolId;

    /**
     * @param bsfFullDnsName - full DNS name of BSF server
     * @param uaSecurityProtocolId - Ua security protocol id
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
        this.uaSecurityProtocolId = uaSecurityProtocolId;

        final byte[] bsfIdBin = createBsfIdBin(bsfFullDnsName, uaSecurityProtocolId);

        this.mBsfIdInByte = bsfIdBin;
        this.mBsfIdHex = FastHex.toStrLo(bsfIdBin);
    }

    /**
     * @param bsfIdBin - BSF_ID as a byte array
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
        this.uaSecurityProtocolId = UaSecurityProtocolId.createFrom5LastOctets(bsfIdBin);
    }

    /**
     * @param bsfFullDnsName - full DNS name of BSF server
     * @param uaSecurityProtocolId - Ua security protocol id
     * @return BSF_ID as a byte array
     */
    private byte[] createBsfIdBin(final String bsfFullDnsName,
            final UaSecurityProtocolId uaSecurityProtocolId) {

        final IKdfParamUtf8Encoder utf8Encoder = new KdfParamUtf8EncoderStandardImpl();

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

    /**
     * @return Ua security protocol id
     */
    public UaSecurityProtocolId getUaSecurityProtocolId() {
        return uaSecurityProtocolId;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Arrays.hashCode(mBsfIdInByte);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        BsfId other = (BsfId) obj;
        if (!Arrays.equals(mBsfIdInByte, other.mBsfIdInByte))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "BsfId [bsfIdBin=" + Arrays.toString(mBsfIdInByte) + ", bsfIdBinHex=" + mBsfIdHex
                + ", bsfFullDnsName=" + mBsfFullDnsName + ", uaSecurityProtocolId="
                + uaSecurityProtocolId + "]";
    }
}
