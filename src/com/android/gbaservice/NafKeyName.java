package com.android.gbaservice;

public enum NafKeyName {
    KS_NAF("Ks_NAF"), KS_EXT_NAF("Ks_ext_NAF");

    private final String mKeyName;

    /**
     * @param keyName - key type name
     */
    private NafKeyName(final String keyName) {
        this.mKeyName = keyName;
    }

    /**
     * @return key type name
     */
    public String getKeyName() {
        return mKeyName;
    }

    @Override
    public String toString() {
        return getKeyName();
    }
}
