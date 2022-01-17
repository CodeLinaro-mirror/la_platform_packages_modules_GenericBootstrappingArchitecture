package com.android.gbaservice.bootstrapping;

import android.util.Base64;

import com.android.gbaservice.bootstrapping.wrappers.Nonce;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

public class DefaultNonceCoder implements INonceCoder {
    private static final String TAG = LogTag.getTag(DefaultNonceCoder.class);

    private final static int RAND_LEN = 16;

    private final static int AUTN_LEN = 16;

    private final static int BASE64_CODING_FLAGS = Base64.DEFAULT;

    /*
     * It decodes nonce from string
     */
    public Nonce decodeNonceString(final String nonceStr) {
        if (nonceStr == null || nonceStr.length() == 0) {
            throw new IllegalArgumentException("nonceStr must be not empty.");
        }

        GbaLog.d(TAG, "decodeNonceString()#started   nonceStr=" + nonceStr);
        GbaLog.d(TAG, "decodeNonceString()#started   nonceStr-length" + nonceStr.length());

        final byte[] decodedData = Base64.decode(nonceStr, BASE64_CODING_FLAGS);


        // displaying nonce after decoding
        /*
        for(byte dD : decodedData) {
            Log.i(TAG, "Base64 decoded nonce " + dD);
        }
        */

        // displaying nonce by making it as string
        String decNonce = new String(decodedData);
        GbaLog.d(TAG, "Base64 decoded nonce :<" + decNonce + ">");
        GbaLog.d(TAG, "Base64 decoded nonce length :<" + decodedData.length +">");
        GbaLog.d(TAG, "Base64 decoded nonce in string-length: " + decNonce.length());



        if (decodedData.length < RAND_LEN + AUTN_LEN) {
            throw new IllegalStateException(
                    "The length of decoded content is less than required.");
        }

        final byte[] rand = new byte[RAND_LEN];
        final byte[] autn = new byte[AUTN_LEN];

        System.arraycopy(decodedData, 0, rand, 0, RAND_LEN);
        System.arraycopy(decodedData, RAND_LEN, autn, 0, AUTN_LEN);

        byte[] serverSpecificData = null;
        int serverSpecificDataLen = decodedData.length - (RAND_LEN + AUTN_LEN);


        // displaying RAND value
        for(byte rD : rand) {
            GbaLog.d(TAG, "Base64 decoded rand " + rD);
        }

        // displaying rand by making it as string
        String decRand = new String(rand);
        GbaLog.d(TAG, "Base64 decoded rand in string " + decRand);
        GbaLog.d(TAG, "Base64 decoded rand length " + rand.length);
        GbaLog.d(TAG, "Base64 decoded rand in string-length " + decRand.length());


        //displaying AUTN value
        for(byte aT : autn) {
            GbaLog.d(TAG, "Base64 decoded autn " + aT);
        }

        // displaying autn by making it as string
        String decAutn = new String(autn);
        GbaLog.d(TAG, "Base64 decoded autn in string " + decAutn);
        GbaLog.d(TAG, "Base64 decoded autn length " + autn.length);
        GbaLog.d(TAG, "Base64 decoded autn in string-length " + decAutn.length());



        if (serverSpecificDataLen > 0) {
            serverSpecificData = new byte[serverSpecificDataLen];
            System.arraycopy(decodedData, RAND_LEN + AUTN_LEN, serverSpecificData, 0,
                    serverSpecificDataLen);
        }

        Nonce nonce = new Nonce(rand, autn, serverSpecificData, nonceStr);
        GbaLog.d(TAG, "decodeNonceString()#finished   nonce=" + nonce);
        return nonce;
    }

    public String encodeNonce(final Nonce nonce) {
        if (nonce == null) {
            throw new IllegalArgumentException("nonceStr must be not empty.");
        }

        GbaLog.d(TAG, "encodeNonce()#started   nonce=" + nonce);

        final byte[] rand = nonce.getRand();
        final byte[] autn = nonce.getAutn();
        final byte[] serverSpecificData = nonce.getServerSpecificData();

        if (rand == null || rand.length != RAND_LEN) {
            throw new IllegalStateException("Something wrong with rand.");
        }
        if (autn == null || autn.length != RAND_LEN) {
            throw new IllegalStateException("Something wrong with autn.");
        }

        final int serverSpecificDataLen = serverSpecificData == null ? 0
                : serverSpecificData.length;

        final int dataLen = rand.length + autn.length + serverSpecificDataLen;
        final byte[] data = new byte[dataLen];

        System.arraycopy(rand, 0, data, 0, RAND_LEN);
        System.arraycopy(autn, 0, data, RAND_LEN, AUTN_LEN);

        if (serverSpecificDataLen > 0) {
            System.arraycopy(serverSpecificData, 0, data, RAND_LEN + AUTN_LEN,
                    serverSpecificDataLen);
        }

        String nonceStr = Base64.encodeToString(data, BASE64_CODING_FLAGS);
        GbaLog.d(TAG, "encodeNonce()#finished   nonceStr=" + nonceStr);
        return nonceStr;
    }
}
