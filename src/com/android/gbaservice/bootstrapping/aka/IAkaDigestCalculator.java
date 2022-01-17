package com.android.gbaservice.bootstrapping.aka;

import java.security.NoSuchAlgorithmException;

public interface IAkaDigestCalculator {
    /*
     * Calculates AKA digest request
     *
     * requestContext - AKA context
     * returns AKA digest request
     * throws AkaDigestCalculationException
     */
    String calculateRequestDigest(AkaDigestCalculationContext requestContext)
            throws NoSuchAlgorithmException;

    /*
     * Calculates AKA digest response
     *
     * lastRequestContext - AKA context
     * res - AKA RES
     * entityBody - HTTP entity body
     * returns AKA digest response
     * throws AkaDigestCalculationException
     */
    String calculateResponseDigest(AkaDigestCalculationContext lastRequestContext, String res,
            String entityBody);

}
