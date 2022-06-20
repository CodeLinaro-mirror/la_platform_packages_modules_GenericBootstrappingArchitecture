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

import java.util.Arrays;

public class NafSessKey {
    private String mBtId;
    private byte[] mNafKeyInByte;
    private String mKeyLifeTime;
    private NafKeyName mNafKeyName;

    /**
     * @return transaction identifier
     */
    public String getBtid() {
        return mBtId;
    }

    /**
     * @param btid transaction identifier
     */
    public void setBtid(final String btid) {
        this.mBtId = btid;
    }

    /**
     * @return key
     */
    public byte[] getKey() {
        return mNafKeyInByte;
    }

    /**
     * @param key key
     */
    public void setKey(final byte[] key) {
        this.mNafKeyInByte = key;
    }

    /**
     * @return keyLifeTime
     */
    public String getKeyLifeTime() {
        return mKeyLifeTime;
    }

    /**
     * @param keyLifeTime keyLifeTime
     */
    public void setKeyLifeTime(final String keyLifeTime) {
        this.mKeyLifeTime = keyLifeTime;
    }

    /**
     * @return NAF key name
     */
    public NafKeyName getNafKeyName() {
        return mNafKeyName;
    }

    /**
     * @param nafKeyName NAF key name
     */
    public void setNafKeyName(NafKeyName nafKeyName) {
        this.mNafKeyName = nafKeyName;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((mBtId == null) ? 0 : mBtId.hashCode());
        result = prime * result + Arrays.hashCode(mNafKeyInByte);
        result = prime * result + ((mKeyLifeTime == null) ? 0 : mKeyLifeTime.hashCode());
        result = prime * result + ((mNafKeyName == null) ? 0 : mNafKeyName.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        NafSessKey other = (NafSessKey) obj;
        if (mBtId == null) {
            if (other.mBtId != null) {
                return false;
            }
        } else if (!mBtId.equals(other.mBtId)) {
            return false;
        }
        if (!Arrays.equals(mNafKeyInByte, other.mNafKeyInByte)) {
            return false;
        }
        if (mKeyLifeTime == null) {
            if (other.mKeyLifeTime != null) {
                return false;
            }
        } else if (!mKeyLifeTime.equals(other.mKeyLifeTime)) {
            return false;
        }
        if (mNafKeyName == null) {
            return other.mNafKeyName == null;
        } else {
            return mNafKeyName.equals(other.mNafKeyName);
        }
    }
}
