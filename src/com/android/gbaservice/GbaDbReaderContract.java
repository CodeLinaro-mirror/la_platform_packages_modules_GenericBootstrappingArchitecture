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

/**
 * A contract class for constants that define table and column names.
 */
public class GbaDbReaderContract {

    /**
     * Static class used to import the entire set of constants defined.
     */
    public static class GbaColumnEntry {
        public static final String TABLE_NAME = "GbaData";
        public static final String ID = "id";
        public static final String SUBSCRIPTION_ID = "subscriptionId";
        public static final String B_TID = "btid";
        public static final String KS_NAF = "naf_Key";
        public static final String KEY_LIFE_TIMER = "keyLifeTimer";
        public static final String NAF_ID = "naf_id";
        public static final String GBA_MODE = "gba_mode";
    }
}
