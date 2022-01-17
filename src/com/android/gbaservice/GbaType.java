package com.android.gbaservice;

public enum GbaType {
    GBA_NONE(0), GBA_ME(1), GBA_U(2);

    private int mTypeVal;

    /**
     * @param typeId - int representation of GBA type
     */
    private GbaType(final int typeId) {
        this.mTypeVal = typeId;
    }

    /**
     * @return int representation of GBA type
     */
    public int getTypeId() {
        return mTypeVal;
    }

}
