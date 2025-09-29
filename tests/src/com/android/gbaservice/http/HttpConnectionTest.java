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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.telephony.TelephonyManager;

import androidx.test.core.app.ApplicationProvider;

import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;

public class HttpConnectionTest {
    @Mock
    HttpURLConnection mMockHttpConnection;
    @Mock
    Context mContext;
    @Mock
    ConnectivityManager mConnectivityManager;
    HttpConnection mHttpConnection;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        Network[] networkInfo = new Network[9];
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(ConnectivityManager.class)).thenReturn(mConnectivityManager);
        when(mConnectivityManager.getAllNetworks()).thenReturn(networkInfo);
    }

    @Test
    public void testCreateAndSendTransactionForHttp() throws IOException {
        mHttpConnection = new MockHttpConnection("mobile_xcap", 0, mContext, 1);
        mHttpConnection.getHttpURLConnection();

        URL url = null;
        try {
            url = new URL("http://bsf.ims.mnc001.mcc001.pub.3gppnetwork.org:80/");
        } catch (Exception e) {
            throw new AssertionError("the test failed", e);
        }

        when(mMockHttpConnection.getResponseCode()).thenReturn(200);
        when(mMockHttpConnection.getContentType()).thenReturn("application/vnd.3gpp.bsf+xml");
        when(mMockHttpConnection.getHeaderField("Server")).thenReturn("3gpp-gba-tmpi");
        DataApp2Stack request = new DataApp2Stack();
        request.setXimei("357439510069023");
        request.setUri("http://bsf.ims.mnc001.mcc001.pub.3gppnetwork.org:80/");
        when(mMockHttpConnection.getURL()).thenReturn(url);
        when(mMockHttpConnection.getInputStream()).thenReturn(InputStream.nullInputStream());

        DataStack2App res = mHttpConnection.createAndSendTransaction(request);

        assertNotNull(res);
        assertEquals(200, res.getStatusCode());
        assertEquals("3gpp-gba-tmpi", res.getServer());
        assertEquals("application/vnd.3gpp.bsf+xml", res.getContentType());
    }

    @Test
    public void testCreateAndSendTransactionForHttps() throws IOException {
        mHttpConnection = new MockHttpConnection("mobile_internet", 0, mContext, 1);
        mHttpConnection.getHttpURLConnection();

        URL url = null;
        try {
            url = new URL("https://bsf.msg.pc.network.com:443/");
        } catch (Exception e) {
            throw new AssertionError("the test failed", e);
        }

        when(mMockHttpConnection.getResponseCode()).thenReturn(200);
        when(mMockHttpConnection.getContentType()).thenReturn("application/vnd.3gpp.bsf+xml");
        when(mMockHttpConnection.getHeaderField("Server")).thenReturn("3gpp-gba-tmpi");
        DataApp2Stack request = new DataApp2Stack();
        request.setUri("https://bsf.msg.pc.network.com:443/");
        when(mMockHttpConnection.getURL()).thenReturn(url);
        when(mMockHttpConnection.getInputStream()).thenReturn(InputStream.nullInputStream());

        DataStack2App res = mHttpConnection.createAndSendTransaction(request);

        assertNotNull(res);
        assertEquals(200, res.getStatusCode());
        assertEquals("3gpp-gba-tmpi", res.getServer());
        assertEquals("application/vnd.3gpp.bsf+xml", res.getContentType());
    }

    @Test
    public void testGetHttpUrlConnection() {
        mHttpConnection = new HttpConnection("mobile_rcs", 0, mContext, 1);

        DataApp2Stack request = new DataApp2Stack();
        request.setUri("https://bsf.msg.pc.network.com:443/");

        DataStack2App res = mHttpConnection.createAndSendTransaction(request);

        verify(mConnectivityManager, atLeastOnce()).getNetworkCapabilities(any());
        assertEquals(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE, res.getStatusCode());
    }

    @Test
    public void testTimeoutException() throws IOException {
        mHttpConnection = new MockHttpConnection("mobile_xcap", 0, mContext, 1);
        mHttpConnection.getHttpURLConnection();

        URL url = null;
        try {
            url = new URL("http://bsf.ims.mnc001.mcc001.pub.3gppnetwork.org:80/");
        } catch (Exception e) {
            throw new AssertionError("the test failed", e);
        }

        doThrow(new SocketTimeoutException("Simulated connection timeout"))
                .when(mMockHttpConnection)
                .connect();
        DataApp2Stack request = new DataApp2Stack();
        request.setXimei("357439510069023");
        request.setUri("http://bsf.ims.mnc001.mcc001.pub.3gppnetwork.org:80/");
        when(mMockHttpConnection.getURL()).thenReturn(url);
        when(mMockHttpConnection.getInputStream()).thenReturn(InputStream.nullInputStream());

        DataStack2App res = mHttpConnection.createAndSendTransaction(request);

        assertEquals(TelephonyManager.GBA_FAILURE_REASON_NETWORK_FAILURE, res.getStatusCode());
    }

    private class MockHttpConnection extends HttpConnection {

        MockHttpConnection(String pdnType, int ratPolicy, Context context, int subId) {
            super(pdnType, ratPolicy, context, subId);
        }

        @Override
        protected void getHttpURLConnection() {
            mHttpConnection.mConnection = mMockHttpConnection;
        }
    }
}
