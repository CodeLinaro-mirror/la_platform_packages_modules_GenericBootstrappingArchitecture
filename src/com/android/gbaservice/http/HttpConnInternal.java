/*
 * Copyright (C) 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.gbaservice.http;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkSpecifier;
import android.net.TelephonyNetworkSpecifier;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;

abstract class HttpConnInternal implements IHttpConnection {
    private static final String MOBILE_XCAP = "mobile_xcap";
    private static final String MOBILE_INTERNET = "mobile_internet";
    private static final String MOBILE_RCS = "mobile_rcs";
    private static final String MOBILE_WIFI = "wifi";

    private static final int RAT_POLICY_DEFAULT = 0;
    private static final int RAT_POLICY_CELLULAR_ONLY = 1;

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
                GbaLog.d("GBA", "networkCapability is not null");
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
                        GbaLog.d("GBA", "networkSpecifier is not null");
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

        int responseCode = httpUrlConn.getResponseCode();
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

            byte[] buff = new byte[2000];
            int bytesRead = 0;

            //mInputStream.read(buff,bytesRead,2000);
            //GbaLog.i("GBA", " stream xml " + buff.toString());

            ByteArrayOutputStream bao = new ByteArrayOutputStream();
            while ((bytesRead = mInputStream.read(buff)) != -1) {
                bao.write(buff, 0, bytesRead);
            }
            //bao.close();
            String xmlBody = bao.toString();
            bao.close();

            response.setParseXmlEntity(xmlBody);
            GbaLog.d("GBA", "getResponsefromConnection  xml string is 3 :"
                    + response.getParseXmlEntity());
        }
        return response;
    }

    protected void setExtraHeader(HttpURLConnection httpUrlConn, DataApp2Stack appData) {
        if (httpUrlConn == null) {
            return;
        }

        httpUrlConn.setRequestProperty("Host", appData.getHost());
        httpUrlConn.setRequestProperty("User-Agent", appData.getUserAgent());
        httpUrlConn.setRequestProperty("Date", appData.getDate());
        httpUrlConn.setRequestProperty("Accept", appData.getAccept());
        if (appData.getXIMEI() != null) {
            httpUrlConn.setRequestProperty("X-TMUS-IMEI", appData.getXIMEI());
        }
        httpUrlConn.setRequestProperty("Authorization", appData.getAuthorization());
    }

    private int convertFromIMSToNetworkCapabilities(String apnType) {
        switch (apnType) {
            case MOBILE_XCAP:
                return NetworkCapabilities.NET_CAPABILITY_XCAP;
            case MOBILE_RCS:
                return NetworkCapabilities.NET_CAPABILITY_RCS;
            case MOBILE_WIFI:
                // R-OS: TRANSPORT_EPDG removed
                return -1;
            case MOBILE_INTERNET:
            default:
                return NetworkCapabilities.NET_CAPABILITY_INTERNET;
        }
    }
}
