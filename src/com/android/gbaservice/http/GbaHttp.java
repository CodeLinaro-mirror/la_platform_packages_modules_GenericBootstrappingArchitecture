package com.android.gbaservice.http;

import android.content.Context;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;

import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.settings.IBsfParams;

import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;

public class GbaHttp {

    private static final String TAG = LogTag.getTag(GbaHttp.class);
    IHTTPConnection mHttpCon;

    public GbaHttp(IBsfParams bsfSettings, String pdn, int nRatPolicy, Context context, int subId) {
        String schema = bsfSettings.getSchema();
        GbaLog.d(TAG, "schema we got " + schema);
        mHttpCon = HTTPTransactionFactory.getCustomHttpConnection(schema, pdn, nRatPolicy, context,
                subId);
    }

    public DataStack2App execute(final DataApp2Stack dataFromApp) throws IOException {
        GbaLog.d(TAG, "request uri " + dataFromApp.getmURI());
        DataStack2App res = mHttpCon.createAndSendTransaction(dataFromApp);
        return res;
    }
}
