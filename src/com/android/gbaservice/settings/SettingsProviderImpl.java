package com.android.gbaservice.settings;

import android.content.Context;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;


public class SettingsProviderImpl implements ISettingsProvider {
    private static final String TAG = LogTag.getTag(SettingsProviderImpl.class);

    private Context mContext = null;
    //private boolean mbIsIsimEnabled;
    //private String mPdnType;

    private IBsfParams mBsfParamsHolder = null;
    private IUaParams mUaParamsHolder = null;

    SettingsProviderImpl() {
        mBsfParamsHolder = new BsfParamsImpl();
        mUaParamsHolder = new UaParamsImpl();
    }

    SettingsProviderImpl(IBsfParams bsfParams, IUaParams uaParams) {
        mBsfParamsHolder = bsfParams;
        mUaParamsHolder =  uaParams;
    }

    public void setContext(Context context) {
        mContext = context;
    }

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
