package com.android.gbaservice.bootstrapping;

import com.android.gbaservice.bootstrapping.wrappers.Nonce;

public interface INonceCoder {
    /*
     * Decodes nonce from string
     */
    Nonce decodeNonceString(final String nonceStr);

    /*
     * It encodes nonce to string
     */
    String encodeNonce(final Nonce nonce);
}
