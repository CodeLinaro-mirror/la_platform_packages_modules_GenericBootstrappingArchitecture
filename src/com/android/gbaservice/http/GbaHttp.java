package com.android.gbaservice.http;

import android.content.Context;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;

import java.io.IOException;

public class GbaHttp {

    private static final String TAG = LogTag.getTag(GbaHttp.class);
    IHttpConnection mHttpCon;

    public GbaHttp(String pdn, int nRatPolicy, Context context, int subId) {
        mHttpCon = HttpTransactionFactory.getCustomHttpConnection(pdn, nRatPolicy, context, subId);
    }

    public DataStack2App execute(final DataApp2Stack dataFromApp) throws IOException {
        GbaLog.d(TAG, "request uri " + dataFromApp.getmURI());
        DataStack2App res = mHttpCon.createAndSendTransaction(dataFromApp);
        return res;
    }
}
