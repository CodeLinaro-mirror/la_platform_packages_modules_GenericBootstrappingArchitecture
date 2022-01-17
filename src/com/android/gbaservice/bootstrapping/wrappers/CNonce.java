package com.android.gbaservice.bootstrapping.wrappers;

import com.android.gbaservice.bootstrapping.aka.DefaultMd5Calculator;
import com.android.gbaservice.bootstrapping.aka.IMd5Calculator;
import com.android.gbaservice.bootstrapping.aka.Md5Result;

import java.security.NoSuchAlgorithmException;
import java.util.Date;

public class CNonce {
    private final String mCNONCE_VALUE;

    private CNonce(String value) {
        super();
        this.mCNONCE_VALUE = value;
    }

    public String getValue() {
        return mCNONCE_VALUE;
    }

    /**
     * @return new instance of cnonce
     * @throws NoSuchAlgorithmException
     */
    public static CNonce create() throws NoSuchAlgorithmException {

        final String dataStr = "" + new Date().getTime();

        IMd5Calculator md5Calculator = new DefaultMd5Calculator();

        final Md5Result md5Result = md5Calculator.calculate(dataStr);

        final String hexVal = md5Result.getHexRepresentation();

        final CNonce cNonce = new CNonce(hexVal);
        return cNonce;
    }

    /**
     * @param val
     * @return new instance of cnonce
     */
    public static CNonce create(final String val) {
        final CNonce cNonce = new CNonce(val);
        return cNonce;
    }

    @Override
    public String toString() {
        return "CNonce [value=" + mCNONCE_VALUE + "]";
    }
}
