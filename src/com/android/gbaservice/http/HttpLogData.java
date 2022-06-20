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

import android.text.TextUtils;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * This file is used to print the log related to HTTP Transaction.
 */
public class HttpLogData {
    private static final String TAG = LogTag.getTag(HttpLogData.class);
    private static final String HTTP_REQUEST_PREFIX = "HTTP REQUEST : ";
    private static final String HTTP_RESPONSE_PREFIX = "HTTP RESPONSE : ";
    private static final String START_STOP_DELIMITER = "----------------------------------------";
    private static final String HTTP_HOST_SCHEME = "Host Scheme : ";
    private static final String HTTP_HOST_NAME = "Host Name   : ";
    private static final String HTTP_HOST_PORT = "Host Port   : ";

    /**
     * Takes URL as a parameter and displays the content present in it for debugging purpose.
     */
    public static void displayOutgoingMessage(HttpURLConnection con) {
        URL strUrlConnection = con.getURL();

        GbaLog.d(TAG, HTTP_REQUEST_PREFIX + START_STOP_DELIMITER);
        GbaLog.d(TAG, HTTP_REQUEST_PREFIX + HTTP_HOST_SCHEME + strUrlConnection.getProtocol());
        GbaLog.d(TAG, HTTP_REQUEST_PREFIX + HTTP_HOST_NAME + strUrlConnection.getHost());
        GbaLog.d(TAG, HTTP_REQUEST_PREFIX + HTTP_HOST_PORT + strUrlConnection.getPort());
        GbaLog.d(TAG, HTTP_REQUEST_PREFIX + START_STOP_DELIMITER);

        GbaLog.d(TAG, con.getRequestMethod() + " "
                + (strUrlConnection.toString().replace("http://" + strUrlConnection.getHost()
                + ":" + strUrlConnection.getPort(), "")) + " HTTP/1.1");

        Map<String, List<String>> properties = con.getRequestProperties();

        if (properties == null) {
            return;
        }

        Set<String> names = properties.keySet();

        if (names == null) {
            return;
        }

        for (String name : names) {
            List<String> values = properties.get(name);

            if (values == null) {
                continue;
            }

            GbaLog.d(TAG, name + ": " + values.get(0));
        }

        GbaLog.d(TAG, HTTP_REQUEST_PREFIX + START_STOP_DELIMITER + "\n\n");
    }

    /**
     * Takes in URL and response body as parameters and displays the result/outcome
     * of Http response for debugging purpose.
     */
    public static void displayIncomingMessage(HttpURLConnection con, String body) {
        GbaLog.d(TAG, "==RECEIVE==>>>\n\n");
        GbaLog.d(TAG, HTTP_RESPONSE_PREFIX + START_STOP_DELIMITER);
        try {
            GbaLog.d(TAG, "HTTP/1.1 " + con.getResponseCode() + " " + con.getResponseMessage());
        } catch (IOException e) {
            GbaLog.i(TAG, "Connection is null");
            e.printStackTrace();
            return;
        }

        int pos = 0;
        String name = null;
        String value = null;

        while (((name = con.getHeaderFieldKey(pos)) != null)
                && ((value = con.getHeaderField(pos)) != null)) {

            GbaLog.d(TAG, name + ": " + value);
            ++pos;
        }
        GbaLog.d(TAG, "\n");

        if (!TextUtils.isEmpty(body)) {
            GbaLog.d(TAG, "payload : \n" + body + "\n\n");
        } else {
            GbaLog.i(TAG, "body is null");
        }
    }
}
