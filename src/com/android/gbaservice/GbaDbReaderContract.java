package com.android.gbaservice;

import android.provider.BaseColumns;

public class GbaDbReaderContract {

    private GbaDbReaderContract() {}

    public static class GbaColumnEntry {
        public static final String TABLE_NAME = "GbaData";
        public static final String _ID = "id";
        public static final String SUBSCRIPTION_ID = "subscriptionId";
        public static final String B_TID = "btid";
        public static final String KS_NAF = "naf_Key";
        public static final String KEY_LIFE_TIMER = "keyLifeTimer";
        public static final String NAF_ID = "naf_id";
        public static final String GBA_MODE = "gba_mode";
    }
}
