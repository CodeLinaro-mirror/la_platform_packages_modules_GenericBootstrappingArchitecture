package com.android.gbaservice.http;

import android.content.Context;
import android.net.Network;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

class HTTPSConnection extends HTTPConnInternal {
    private static final String TAG = "GBA";

    public HttpsURLConnection mConnection = null;
    protected URL mConnectionUrl = null;
   // protected InputStream mInputStream = null; // NOT REQUIRED WBT_FIX

    HTTPSConnection(String pdn_type, int ratPolicy, Context context, int subId) {
        mPdnType = pdn_type;
        mRatPolicy = ratPolicy;
        mContext = context;
        mSubId = subId;
    }

    private static void trustAllHosts() {
        // Create a trust manager that does not validate certificate chains

        KeyStore trustStore;
        try {
            trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
            trustStore.load(null, null);
        } catch (Exception e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
            trustStore = null;
        }
        custTrustManager tm = new custTrustManager(trustStore);
        TrustManager[] trustAllCerts = new TrustManager[] {
            tm
        };

        // Install the all-trusting trust manager
        try {
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public DataStack2App createAndSendTransaction(DataApp2Stack appData) throws IOException {
        GbaLog.i(TAG, "createAndSendTransaction");
         //To-do the update for HttpURLConnection
        try {
            mConnectionUrl = new URL(appData.getmURI());
        } catch (MalformedURLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        Network nw = getPdnBasedNetwork();
        if(nw == null) {
            GbaLog.e(TAG, "network null so can't open conncetion - so opening on default one");
            mConnection = (HttpsURLConnection) mConnectionUrl.openConnection();
        } else {
            GbaLog.e(TAG, "network is not null so can open conncetion - " +
                    "so opening on specific pdn");
            mConnection = (HttpsURLConnection)nw.openConnection(mConnectionUrl);
        }

        GbaLog.d(TAG, "mConnection status " + mConnection);

        // mConnection = (HttpsURLConnection)mConnectionUrl.openConnection();
        // Sets timer values
        mConnection.setConnectTimeout(25000);
        mConnection.setReadTimeout(10000);

        mConnection.setRequestMethod("GET");
        mConnection.setRequestProperty("Connection", "Keep-Alive");
        //mConnection.setDoInput(true);
        //mConnection.setDoOutput(true);
        setExtraHeader(mConnection,appData);

        HTTPLogData.displayOutgoingMessage(mConnection);

        mConnection.connect();
        //GbaLog.i("https", "mConnection connected? " +  mConnection.connected);
        GbaLog.d(TAG, "mConnection connect  " +  mConnection.getURL());
        DataStack2App response = getResponsefromConnection(mConnection);
        //WBT_FIX {
        if (response == null) {
            GbaLog.e(TAG , "Response from the Connection is Null, " +
                    "something wrong with the connection!!!");
            return null;
        }
        //WBT_FIX }

        HTTPLogData.displayIncomingMessage(mConnection, response.getParseXmlEntity());

        return response;
    }
}
