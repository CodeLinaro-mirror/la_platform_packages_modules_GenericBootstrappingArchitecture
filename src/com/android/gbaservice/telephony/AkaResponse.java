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

package com.android.gbaservice.telephony;

/**
 * It provides the AKA response calculated while performing authentication
 */
public class AkaResponse implements IAutsAndResProvider {
    private final byte[] mCK;
    private final byte[] mIK;
    private final byte[] mAUTS;
    private final byte[] mRES;
    private final boolean mNeedAutsOnly;

    public AkaResponse(final byte[] ck, final byte[] ik,
            final byte[] auts, final byte[] res, final boolean bAuts) {
        this.mCK = ck;
        this.mIK = ik;
        this.mAUTS = auts;
        this.mRES = res;
        this.mNeedAutsOnly = bAuts;
    }

    public byte[] getCk() {
        return mCK;
    }

    public byte[] getIk() {
        return mIK;
    }

    public byte[] getAuts() {
        return mAUTS;
    }

    public byte[] getRes() {
        return mRES;
    }

    public boolean getAutsOnly() {
        return mNeedAutsOnly;
    }
}
