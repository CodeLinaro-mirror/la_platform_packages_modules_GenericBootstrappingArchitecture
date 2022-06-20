/*
 * Copyright (C) 2021 The Android Open Source Project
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

package com.android.gbaservice.bootstrapping;

import android.util.Base64;

import com.android.gbaservice.util.GbaLog;

public class TmpiProvider {
    private static final String TMPI_PREFIX = "@tmpi.bsf.3gppnetwork.org";
    private static final String TAG = "TmpiProvider";
    private String tmpiValue;

    public TmpiProvider() {
        super();
    }

    public void calculateTmpi(byte[] kdfTmpi) {
        GbaLog.i(TAG, "calculateTmpi");

        final byte[] mostSignificant24Octets = calculate24MostSignificantOctet(kdfTmpi);

        final String encodeOctets = base64EncodeByte(mostSignificant24Octets);

        this.tmpiValue = encodeOctets + TMPI_PREFIX;
    }

    private byte[] calculate24MostSignificantOctet(final byte[] kdfTmpi) {
        final byte[] result = new byte[24];
        System.arraycopy(kdfTmpi, 0, result, 0, 24);
        return result;
    }

    private String base64EncodeByte(final byte[] mostSignificant24Octets) {
        final String result = Base64.encodeToString(mostSignificant24Octets, Base64.DEFAULT);
        return result;
    }

    public String getTmpiValue() {
        return tmpiValue;
    }

    public boolean isTmpiAvailable() {
        final boolean result = true;
        GbaLog.d(TAG, "isTmpiAvailable()   result=" + result);
        return result;
    }
}
