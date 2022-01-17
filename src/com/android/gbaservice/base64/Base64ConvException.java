package com.android.gbaservice.base64;

public class Base64ConvException extends Exception {
    public Base64ConvException(String msg) {
        super(msg);
    }

    public Base64ConvException(final String detailMsg, final Throwable throwable) {
        super(detailMsg, throwable);
    }
}
