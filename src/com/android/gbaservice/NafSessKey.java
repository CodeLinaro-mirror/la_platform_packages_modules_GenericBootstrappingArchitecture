package com.android.gbaservice;

import com.android.gbaservice.time.IUtcTimeStringRepresentation;
import com.android.gbaservice.time.UtcTime;

import java.util.Arrays;

public class NafSessKey {
    private String mBtId;

    private byte[] mNafKeyInByte;

    private String mKeyLifeTime;

    private NafKeyName mNafKeyName;

    private final IUtcTimeStringRepresentation mKEY_CREATION_TIME_UTC;

    public NafSessKey() {
        super();
        this.mKEY_CREATION_TIME_UTC = UtcTime.getCurrent();
    }

    /**
     * @param btid - transaction identifier
     * @param key - key
     * @param keylifetime - key life time
     */
    public NafSessKey(final String btid, final byte[] key, final String keylifetime) {
        super();
        this.mBtId = btid;
        this.mNafKeyInByte = key;
        this.mKeyLifeTime = keylifetime;
        this.mKEY_CREATION_TIME_UTC = UtcTime.getCurrent();
    }

    /**
     * @return transaction identifier
     */
    public String getBtid() {
        return mBtId;
    }

    /**
     * @param btid - transaction identifier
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
     * @param key - key
     */
    public void setKey(final byte[] key) {
        this.mNafKeyInByte = key;
    }

    /**
     * @return key life time
     */
    public String getKeylifetime() {
        return mKeyLifeTime;
    }

    /**
     * @param keylifetime - key life time
     */
    public void setKeylifetime(final String keylifetime) {
        this.mKeyLifeTime = keylifetime;
    }

    /**
     * @return NAF key name
     */
    public NafKeyName getNafKeyName() {
        return mNafKeyName;
    }

    /**
     * @param nafKeyName - NAF key name
     */
    public void setNafKeyName(NafKeyName nafKeyName) {
        this.mNafKeyName = nafKeyName;
    }

    /**
     * @return the keyCreationTimeUtc
     */
    public IUtcTimeStringRepresentation getKeyCreationTimeUtc() {
        return mKEY_CREATION_TIME_UTC;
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
            if (other.mNafKeyName != null) {
                return false;
            }
        } else if (!mNafKeyName.equals(other.mNafKeyName)) {
            return false;
        }
        return true;
    }
}
