package com.android.gbaservice.bootstrapping;

import android.util.Base64;

import com.android.gbaservice.util.GbaLog;

public class TmpiProvider {

    private final static String sTMPI_PREFIX = "@tmpi.bsf.3gppnetwork.org";

    private static final String TAG = "TmpiProvider";

    private String tmpiValue;

    public TmpiProvider() {
        super();
    }

    public void calculateTmpi(byte[] kdfTmpi) {
        GbaLog.i(TAG, "calculateTmpi");

        final byte[] mostSignificant24Octets = calculate24MostSignificantOctet(kdfTmpi);

        final String encodeOctets = base64EncodeByte(mostSignificant24Octets);

        this.tmpiValue = encodeOctets + sTMPI_PREFIX;

        //final Tmpi newTmpiValue = new Tmpi(tmpiValue);    // TODO

        //lastTmpiRef.set(newTmpiValue);                    // TODO
    }

    private byte[] calculate24MostSignificantOctet(final byte[] kdfTmpi) {
        GbaLog.i(TAG, "calculate24MostSignificantOctet");
        final byte[] result = new byte[24];
        System.arraycopy(kdfTmpi, 0, result, 0, 24);
        return result;
    }

    private String base64EncodeByte(final byte[] mostSignificant24Octets) {
        GbaLog.i(TAG, "base64EncodeByte");
        final String result = Base64.encodeToString(mostSignificant24Octets,Base64.DEFAULT);
        return result;
    }

    public String getTmpiValue() {
        return tmpiValue;
    }

    public boolean isTmpiAvailable() {
        final boolean result = true;
        GbaLog.d(TAG, "isTmpiAvailable()   result=" + result);
        return result;
    }
}
