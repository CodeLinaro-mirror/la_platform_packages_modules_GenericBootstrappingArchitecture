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

package com.android.gbaservice;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.IBinder;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.gba.GbaService;

import com.android.gbaservice.settings.GbaRequestData;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AospGbaService extends GbaService {
    private final String TAG = LogTag.getTag(AospGbaService.class);
    private Queue<GbaRequestData> mData = null;
    private final ExecutorService mGbaRequestExecutor;
    private GbaAuthManagerImpl mGbaAuthManagerImpl;

    public AospGbaService() {
        mGbaRequestExecutor = Executors.newSingleThreadExecutor();
        mData = new ConcurrentLinkedQueue<>();
        GbaLog.d(TAG, "GBA service created");
    }

    @Override
    public void onAuthenticationRequest(int subscriptionId, int token, int appType,
            Uri nafUrl, byte[] securityProtocol, boolean forceBootStrapping) {
        //Default implementation should be overridden by vendor Gba Service. Vendor Gba Service
        //should handle the gba bootstrap authentication request, and call reportKeysAvailable or
        //reportAuthenticationFailure to notify the caller accordingly.
        //reportAuthenticationFailure(
        //        token, TelephonyManager.GBA_FAILURE_REASON_FEATURE_NOT_SUPPORTED);

        //Adding data to the queue
        //Since one request is already started, successive requests will be added to the queue
        GbaLog.d(TAG, "Updating Data queue with requests");
        GbaRequestData requestData = new GbaRequestData(subscriptionId, token, appType, nafUrl,
                securityProtocol, forceBootStrapping);
        mData.offer(requestData);
        if (mData.size() == 1) {
            handleMultipleGbaRequests();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        Context context = getApplicationContext();
        mGbaAuthManagerImpl = new GbaAuthManagerImpl(context);
        return super.onBind(intent);
    }

    @Override
    public void onDestroy() {
        GbaLog.d(TAG, "GBA service destroyed");
        mData = null;
        mGbaRequestExecutor.shutdown();
        super.onDestroy();
    }

    /**
     * Method to handle Multiple GBA requests
     */
    private void handleMultipleGbaRequests() {
        GbaLog.d(TAG, "Handling Multiple requests");
        GbaRequestData reqData = mData.peek();
        if (reqData != null) {
            mGbaRequestExecutor.execute(() -> performGba(reqData));
        }
    }

    /**
     * Logic to perform GBA procedure is handled here
     * Also check whether Queue contains next GBA Request, if TRUE
     * we will perform GBA procedure for the next request
     */
    private void performGba(GbaRequestData requestData) {
        int slotId = SubscriptionManager.getSlotIndex(requestData.getSubscriptionId());
        if (!SubscriptionManager.isValidSlotIndex(slotId)) {
            GbaLog.d(TAG, "GBA failure: " + TelephonyManager.GBA_FAILURE_REASON_UNKNOWN);
            reportAuthenticationFailure(requestData.getToken(),
                    TelephonyManager.GBA_FAILURE_REASON_UNKNOWN);
        } else {
            int responseCode = 0;
            IGbaParams gbaParams = mGbaAuthManagerImpl.performGbaAuthentication(
                    requestData.getSubscriptionId(), requestData.getToken(),
                    requestData.getAppType(), requestData.getNafUrl(),
                    requestData.getSecurityProtocol(), requestData.getForceBootstrapping());
            if (gbaParams != null) {
                responseCode = gbaParams.getResponseCode();
            }
            if (responseCode == 200) {
                GbaLog.d(TAG, "GBA authentication is success");
                reportKeysAvailable(requestData.getToken(), gbaParams.getKsNaf(),
                        gbaParams.getBTid());
            } else {
                GbaLog.d(TAG, "GBA authentication is failed");
                reportAuthenticationFailure(requestData.getToken(), responseCode);
            }
        }
        //Used to remove the request from Queue after authentication is done.
        if (mData != null && !mData.isEmpty()) {
            mData.poll();
            handleMultipleGbaRequests();
        }
    }
}
