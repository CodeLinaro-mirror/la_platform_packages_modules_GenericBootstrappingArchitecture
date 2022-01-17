package com.android.gbaservice.http;

import android.content.Context;

class HTTPTransactionFactory {
    protected static IHTTPConnection getCustomHttpConnection(String strSchema,
            String strPdn, int nRatPolicy, Context context, int subId) {
        if (strSchema.equalsIgnoreCase("https")) {
            return new HTTPSConnection(strPdn, nRatPolicy, context, subId);
        } else {
            return new HTTPConnection(strPdn, nRatPolicy, context, subId);
        }
    }
}
