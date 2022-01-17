package com.android.gbaservice.bootstrapping.wrappers;

public enum GbaType {
    GBA_ME("3gpp-gba"),
    GBA_U("3gpp-gba-uicc");

    private final String mValue;

    private GbaType(String value) {
        this.mValue = value;
    }

    public String getValue() {
        return mValue;
    }
}
