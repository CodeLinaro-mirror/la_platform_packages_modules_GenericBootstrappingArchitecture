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

package com.android.gbaservice.http;

import android.content.Context;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;

import java.io.IOException;

/**
 * This class executes the HTTP requests to perform GBA Authentication
 */
public class GbaHttp {
    private static final String TAG = LogTag.getTag(GbaHttp.class);
    IHttpConnection mHttpCon;

    public GbaHttp(String pdn, int nRatPolicy, Context context, int subId) {
        mHttpCon = HttpTransactionFactory.getCustomHttpConnection(pdn, nRatPolicy, context, subId);
    }

    /**
     * It initiates HTTP request
     * @param dataFromApp input data required to send HTTP request
     * @return response received from HTTP request
     * @throws IOException if request isn't successful
     */
    public DataStack2App execute(final DataApp2Stack dataFromApp) throws IOException {
        GbaLog.d(TAG, "request uri " + dataFromApp.getUri());
        DataStack2App res = mHttpCon.createAndSendTransaction(dataFromApp);
        return res;
    }
}
