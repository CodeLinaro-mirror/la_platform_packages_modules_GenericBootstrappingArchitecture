package com.android.gbaservice.http;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkSpecifier;
import android.net.TelephonyNetworkSpecifier;

import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;

abstract class HTTPConnInternal implements IHTTPConnection {
    private final static String MOBILE_XCAP = "mobile_xcap";
    private final static String MOBILE_INTERNET = "mobile_internet";
    private final static String MOBILE_RCS = "mobile_rcs";
    private final static String MOBILE_WIFI = "wifi";

    private final static int RAT_POLICY_DEFAULT       = 0;
    private final static int RAT_POLICY_CELLULAR_ONLY = 1;

    protected Context mContext;
    protected String mPdnType;
    protected int mRatPolicy = RAT_POLICY_DEFAULT; // if 0, don't care
    protected int mSubId;

    protected InputStream mInputStream = null;

    protected Network getPdnBasedNetwork() {
        Network network = null;
        if (mContext == null) {
            return null;
        }
        ConnectivityManager cm = mContext.getSystemService(ConnectivityManager.class);
        if (cm == null) {
            return null;
        }

        int netCapaType = convertFromIMSToNetworkCapabilities(mPdnType);

        if (netCapaType < 0) {
            // R-OS: If PDN type is Wi-Fi, use the default data connection.
            return null;
        }

        Network[] nws = cm.getAllNetworks();
        if (nws == null) {
            GbaLog.e("GBA", "networks are null");
            return null;
        }

        for (Network nw : nws) {
            NetworkCapabilities networkCapability = cm.getNetworkCapabilities(nw);
            if (networkCapability != null) {
                if (networkCapability.hasCapability(netCapaType)) {
                    if (netCapaType == NetworkCapabilities.NET_CAPABILITY_INTERNET
                        && mRatPolicy == RAT_POLICY_CELLULAR_ONLY) {
                        if (networkCapability.hasTransport(
                                NetworkCapabilities.TRANSPORT_CELLULAR)) {
                            network = nw;
                        } else {
                            continue;
                        }
                    } else {
                        network = nw;
                    }

                    NetworkSpecifier ns = networkCapability.getNetworkSpecifier();
                    if (ns != null && ns instanceof TelephonyNetworkSpecifier) {
                        TelephonyNetworkSpecifier tns = new TelephonyNetworkSpecifier.Builder()
                               .setSubscriptionId(mSubId).build();
                        if (tns.equals(ns)) {
                            GbaLog.i("GBA", "find network for SubId : " + mSubId);
                            break;
                        }
                    }
                }
            }
        }
        return network;
    }

    public DataStack2App getResponsefromConnection(HttpURLConnection httpUrlConn)
            throws IOException {
        if (httpUrlConn == null) {
            return null;
        }

        DataStack2App response = new DataStack2App();

        int responseCode =  httpUrlConn.getResponseCode();
        String serverHeader = httpUrlConn.getHeaderField("Server");
        String contentType = httpUrlConn.getContentType();

        GbaLog.i("GBA", "mConnection.getResponseCode() " + responseCode);
        GbaLog.i("GBA", "mConnection.getHeaderField server " + serverHeader);
        GbaLog.i("GBA", "mConnection.getCintentType " + contentType);

        response.setStatusCode(responseCode);
        response.setServer(serverHeader);
        response.setContentType(contentType);

        String authnticateHeader = httpUrlConn.getHeaderField("WWW-Authenticate");
        if (authnticateHeader != null) { // 401 Case
            response.setWWWAuthenticate(authnticateHeader);
            response.setWWWAuthInfo(null);
        } else {
            GbaLog.i("GBA", " this is 2nd GET so no authenticate ");
            authnticateHeader = httpUrlConn.getHeaderField("Authentication-Info");
            response.setWWWAuthInfo(authnticateHeader);
            response.setWWWAuthenticate(null);
        }

        if (responseCode == 200) {
            GbaLog.i("GBA", " 2nd GET should hav xml so open data stream ");

            mInputStream = httpUrlConn.getInputStream();
            GbaLog.i("GBA", " 2nd opened stream" + mInputStream);
            int avail = mInputStream.available();
            GbaLog.i("GBA", " 2nd opened stream available bytes " + avail);

            byte buff[] = new byte[2000];
            int bytesRead = 0;

            //mInputStream.read(buff,bytesRead,2000);
            //GbaLog.i("GBA", " stream xml " + buff.toString());

            ByteArrayOutputStream bao = new ByteArrayOutputStream();
            while((bytesRead = mInputStream.read(buff)) != -1) {
                 bao.write(buff, 0, bytesRead);
            }
            //bao.close();
            String xmlBody = bao.toString();
            bao.close();

            response.setParseXmlEntity(xmlBody);
            GbaLog.d("GBA", "getResponsefromConnection  xml string is 3 :" +
                    response.getParseXmlEntity());
        }
        return response;
    }

    protected void setExtraHeader(HttpURLConnection httpUrlConn, DataApp2Stack appData) {
        if (httpUrlConn == null) {
            return;
        }

        httpUrlConn.setRequestProperty("Host", appData.getHost());
        httpUrlConn.setRequestProperty("User-Agent", appData.getUserAgent() );
        httpUrlConn.setRequestProperty("Date", appData.getDate());
        httpUrlConn.setRequestProperty("Accept", appData.getAccept());
        if(appData.getXIMEI()!= null) {
            httpUrlConn.setRequestProperty("X-TMUS-IMEI", appData.getXIMEI());
        }
        httpUrlConn.setRequestProperty("Authorization", appData.getAuthorization());
    }

    private int convertFromIMSToNetworkCapabilities(String apnType) {
        switch(apnType) {
        case MOBILE_XCAP :
            return NetworkCapabilities.NET_CAPABILITY_XCAP;
        case MOBILE_RCS :
            return NetworkCapabilities.NET_CAPABILITY_RCS;
        case MOBILE_WIFI :
            // R-OS: TRANSPORT_EPDG removed
            return -1;
        case MOBILE_INTERNET :
        default :
             return NetworkCapabilities.NET_CAPABILITY_INTERNET;
        }
    }
}
