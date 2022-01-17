package com.android.gbaservice.kdf;

public interface IKdfParamUtf8Encoder {
    /*
     * Encodes a string and returns UTF-8 byte representation
     */
    byte[] getUtf8Bytes(String str);
}
