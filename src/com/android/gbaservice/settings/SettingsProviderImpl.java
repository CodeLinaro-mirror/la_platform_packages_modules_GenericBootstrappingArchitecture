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

package com.android.gbaservice.settings;

import android.content.Context;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

/**
 * It is used to access BSF settings and UserAgent settings
 */
public class SettingsProviderImpl implements ISettingsProvider {
    private static final String TAG = LogTag.getTag(SettingsProviderImpl.class);
    private Context mContext = null;
    private IBsfParams mBsfParamsHolder = null;
    private IUaParams mUaParamsHolder = null;

    SettingsProviderImpl(IBsfParams bsfParams, IUaParams uaParams) {
        mBsfParamsHolder = bsfParams;
        mUaParamsHolder = uaParams;
    }

    public void setContext(Context context) {
        mContext = context;
    }

    /**
     * @return application context
     */
    public Context getContext() {
        if (mContext == null) {
            GbaLog.e(TAG, "mContext == null");
        }

        return mContext;
    }

    public IBsfParams getBsfSettings() {

        return mBsfParamsHolder;
    }

    public IUaParams getUserAgentSettings() {

        return mUaParamsHolder;
    }
}
