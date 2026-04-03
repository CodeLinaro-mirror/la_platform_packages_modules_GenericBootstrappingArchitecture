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
import android.net.Network;
import android.telephony.TelephonyManager;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

class HttpConnection extends HttpConnInternal {
    private static final String TAG = "GBA";
    protected HttpURLConnection mConnection = null;
    protected URL mConnectionUrl = null;
    private String mUri;

    HttpConnection(String pdnType, int ratPolicy, Context context, int subId) {
        mPdnType = pdnType;
        mRatPolicy = ratPolicy;
        mContext = context;
        mSubId = subId;
    }

    protected void getHttpURLConnection() throws IOException {
        try {
            mConnectionUrl = new URL(mUri);
        } catch (MalformedURLException e) {
            e.printStackTrace();
            return;
        }
        Network nw = getPdnBasedNetwork();
        if (mConnection == null || mConnection.getResponseCode() == 401) {
            if (nw == null) {
                GbaLog.e(TAG, "network is null so opening connection on default one");
                mConnection = (HttpURLConnection) mConnectionUrl.openConnection();
            } else {
                GbaLog.e(TAG, "network is there so can open connection - on "
                        + mPdnType + "pdn");
                mConnection = (HttpURLConnection) nw.openConnection(mConnectionUrl);
            }
        }
    }

    public DataStack2App createAndSendTransaction(DataApp2Stack appData) {
        mUri = appData.getUri();
        int connectionTimeoutMs = appData.getHttpConnectionTimeoutMs();

        try {
            getHttpURLConnection();

            GbaLog.d(TAG, "mConnection status " + mConnection);
            // Sets timer values
            mConnection.setConnectTimeout(connectionTimeoutMs);
            mConnection.setReadTimeout(10000);
            mConnection.setRequestMethod("GET");
            mConnection.setRequestProperty("Connection", "Keep-Alive");
            if (mConnection instanceof HttpsURLConnection) {
                trustAllCerts();
                ((HttpsURLConnection) mConnection).setHostnameVerifier((hostname, session) -> true);
            }

            setExtraHeader(mConnection, appData);
            HttpLogData.displayOutgoingMessage(mConnection);

            mConnection.connect();

            GbaLog.d(TAG, "mConnection connect  " + mConnection.getURL());

            DataStack2App response = getResponseFromConnection(mConnection);
            if (response == null) {
                GbaLog.e(TAG, "Response from the Connection is Null, "
                        + "something wrong with the connection!!!");
                return null;
            }
            HttpLogData.displayIncomingMessage(mConnection, response.getParseXmlEntity());
            return response;
        } catch (SocketTimeoutException e) {
            DataStack2App response = new DataStack2App();
            response.setStatusCode(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE);
            GbaLog.e(TAG, "Connection timed out after 25 seconds: " + e.getMessage());
            return response;
        } catch (Exception e) {
            DataStack2App response = new DataStack2App();
            response.setStatusCode(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE);
            GbaLog.e(TAG, "Exception thrown : " + e.getMessage());
            return response;
        }
    }

    private void trustAllCerts() {
        TrustManager[] trustAllCerts = new TrustManager[] {
                new X509TrustManager() {
                    public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                        return new java.security.cert.X509Certificate[] {};
                    }

                    public void checkClientTrusted(java.security.cert.X509Certificate[] chain,
                            String authType) throws java.security.cert.CertificateException {
                    }

                    public void checkServerTrusted(java.security.cert.X509Certificate[] chain,
                            String authType) throws java.security.cert.CertificateException {
                    }
                }
        };

        try {
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());

            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
        } catch (Exception e) {
            GbaLog.e(TAG, e.toString(), e);
        }
    }
}
