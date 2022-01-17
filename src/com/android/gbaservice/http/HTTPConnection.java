package com.android.gbaservice.http;

import android.net.Network;
import android.content.Context;

import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

class HTTPConnection extends HTTPConnInternal {
    private static final String TAG = "GBA";

    protected HttpURLConnection mConnection = null;
    protected URL mConnectionUrl = null;

    HTTPConnection(String pdn_type, int ratPolicy, Context context, int subId) {
        mPdnType = pdn_type;
        mRatPolicy = ratPolicy;
        mContext = context;
        mSubId = subId;
    }

    public DataStack2App createAndSendTransaction(DataApp2Stack appData) throws IOException {
        //To-do the update for HttpURLConnection
        try {
            mConnectionUrl = new URL(appData.getmURI());
        } catch (MalformedURLException e) {
        // TODO Auto-generated catch block
            e.printStackTrace();
        }

        Network nw = getPdnBasedNetwork();
        if(nw == null) {
            GbaLog.e(TAG , "network null so can't open conncetion - so opening on default one");
            mConnection = (HttpURLConnection) mConnectionUrl.openConnection();
        } else {
            GbaLog.e(TAG , "network is there so can open conncetion - on " + mPdnType + "pdn");
            mConnection = (HttpURLConnection)nw.openConnection(mConnectionUrl);
        }

        GbaLog.d(TAG, "mConnection status " + mConnection);
        // Sets timer values
        mConnection.setConnectTimeout(25000);
        mConnection.setReadTimeout(10000);
        mConnection.setRequestMethod("GET");
        mConnection.setRequestProperty("Connection", "Keep-Alive");
        //mConnection.setDoInput(true);
        setExtraHeader(mConnection,appData);
        HTTPLogData.displayOutgoingMessage(mConnection);

        mConnection.connect();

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
