package com.android.gbaservice.bootstrapping;

import com.android.gbaservice.bootstrapping.wrappers.CNonce;

import java.security.NoSuchAlgorithmException;

/*
 * Interface for cnonce provider
 */
public class CNonceProvider {
    /*
     * Creates and returns new cnonce
     */
    public CNonce create() throws NoSuchAlgorithmException {
        final CNonce cNonce = CNonce.create();
        return cNonce;
    }
}
