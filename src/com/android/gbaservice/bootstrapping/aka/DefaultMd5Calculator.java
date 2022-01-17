package com.android.gbaservice.bootstrapping.aka;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DefaultMd5Calculator implements IMd5Calculator {
    private static final String ALGORITHM_MD5 = "MD5";

    private MessageDigest messageDigest;

    public DefaultMd5Calculator() throws NoSuchAlgorithmException {
        super();
        this.messageDigest = MessageDigest.getInstance(ALGORITHM_MD5);
    }

    /*
     * It calculates MD5
     * @see
     * gba.bootstrapping.aka.Md5Calculator#calculate(java.lang.String)
     */
    public Md5Result calculate(final String dataStr) {

        final byte[] data = dataStr.getBytes();

        final Md5Result md5Result = calculate(data);
        return md5Result;
    }

    /*
     * It calculates MD5
     * @see
     * gba.bootstrapping.aka.Md5Calculator#calculate(byte[])
     */
    public Md5Result calculate(final byte[] data) {

        messageDigest.reset();

        final byte[] digestRes = messageDigest.digest(data);

        final Md5Result md5Result = new Md5Result(digestRes);
        return md5Result;
    }
}
