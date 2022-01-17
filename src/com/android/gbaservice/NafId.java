package com.android.gbaservice;

import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.kdf.ByteArrayWriter;
import com.android.gbaservice.kdf.IKdfParamUtf8Encoder;
import com.android.gbaservice.kdf.KdfParamUtf8EncoderStandardImpl;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import java.util.Arrays;

public class NafId {
    private final byte[] mNAFID;

    private final String mNAFID_HEX;

    private final String mNAF_FQDN;

    private final UaSecurityProtocolId uaSecurityProtocolId;


    /**
     * @param nafFqdn - FQDN of NAF
     * @param nafSecurProtocolId - Ua security protocol id
     */
    public NafId(final String nafFqdn, final byte[] nafSecurProtocolId) {
        super();

        if (nafFqdn == null) {
            throw new IllegalArgumentException("The parameter nafFqdn must be not null.");
        }

        if (nafSecurProtocolId == null) {
            throw new IllegalArgumentException(
                    "The parameter nafSecurProtocolId must be not null.");
        }
        if (nafSecurProtocolId.length != UaSecurityProtocolId.LENGTH) {
            throw new IllegalArgumentException(
                    "The length of the parameter nafSecurProtocolId must be equal to 5. CerLen="
                    + nafSecurProtocolId.length);
        }

        final byte[] nafIdBin = createNafIdBin(nafFqdn, nafSecurProtocolId);

        this.mNAFID = nafIdBin;
        this.mNAFID_HEX = FastHex.toStrLo(nafIdBin);
        this.mNAF_FQDN = nafFqdn;
        this.uaSecurityProtocolId = UaSecurityProtocolId.createFrom5LastOctets(nafSecurProtocolId);
    }

    /**
     * @param nafIdBin - NAF_ID as a byte array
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
     * @param nafFqdn - FQDN of NAF
     * @param nafSecurProtocolId - Ua security protocol id
     * @return NAF_ID as a byte array
     */
    private byte[] createNafIdBin(final String nafFqdn, final byte[] nafSecurProtocolId) {

        final IKdfParamUtf8Encoder utf8Encoder = new KdfParamUtf8EncoderStandardImpl();

        final byte[] nafFqdnBytes = utf8Encoder.getUtf8Bytes(nafFqdn);

        GbaLog.d("GBA", "CreateNafIdBin:FQDN to calculate response is nafFqdn= " + nafFqdn);

        final ByteArrayWriter byteArrayWriter = new ByteArrayWriter(nafFqdnBytes.length
                + UaSecurityProtocolId.LENGTH);

        byteArrayWriter.write(nafFqdnBytes);
        byteArrayWriter.write(nafSecurProtocolId);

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
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Arrays.hashCode(mNAFID);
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
        NafId other = (NafId) obj;
        if (!Arrays.equals(mNAFID, other.mNAFID)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "NafId [nafIdBin=" + Arrays.toString(mNAFID) + ", nafIdBinHex=" + mNAFID_HEX
                + ", nafFqdn=" + mNAF_FQDN + ", uaSecurityProtocolId=" + uaSecurityProtocolId + "]";
    }

    /**
     * It creates new instance of NafId
     *
     * @param nafIdBytes - NAF_ID as a byte array
     * @return new instance
     */
    public static NafId createFromBytes(final byte[] nafIdBytes) {
        final NafId nafId = new NafId(nafIdBytes);
        return nafId;
    }

    /**
     * It creates new instance of NafId
     *
     * @param nafFqdn - FQDN of NAF
     * @param nafSecurProtocolId - security protocol id for NAF
     * @return new instance
     */
    public static NafId createFromNafFqdnAndProtocolId(final String nafFqdn,
            final byte[] nafSecurProtocolId) {
        final NafId nafId = new NafId(nafFqdn, nafSecurProtocolId);
        return nafId;
    }
}
