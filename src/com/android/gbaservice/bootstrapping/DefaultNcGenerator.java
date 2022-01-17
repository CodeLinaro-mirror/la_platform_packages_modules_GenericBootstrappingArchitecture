package com.android.gbaservice.bootstrapping;

import java.util.regex.Pattern;

public class DefaultNcGenerator implements INcGenerator {
    private final static String sPATTERN = "0123456789abcdef";

    private final static byte sMAX_IN_POS = 15;

    private byte[] mCurrentVal;

    public DefaultNcGenerator() {
        super();
        reInit();
    }

    private void reInit() {
        this.mCurrentVal = new byte[] {0, 0, 0, 0, 0, 0, 0, 0};
    }

    public String getNextNc() {
        calculateNext();
        String res = getStringRepresentation();
        return res;
    }

    public String getNextNc(final String currentNc) {
        if (currentNc == null
                || currentNc.length() != mCurrentVal.length
                || !Pattern.compile("^[0-9abcdef]{" + mCurrentVal.length + "}$").matcher(currentNc)
                .matches()) {
            throw new IllegalArgumentException("Something wrong with value of currentNc="
                    + currentNc);
        }

        for (int i = 0; i < mCurrentVal.length; i++) {
            mCurrentVal[i] = (byte) sPATTERN.indexOf(currentNc.charAt(i));
        }

        calculateNext();

        String res = getStringRepresentation();
        return res;
    }

    private String getStringRepresentation() {
        StringBuffer buf = new StringBuffer();
        for (int i = 0; i < mCurrentVal.length; i++) {
            buf.append(sPATTERN.charAt(mCurrentVal[i]));
        }
        return buf.toString();
    }

    private void calculateNext() {
        int curIndex = mCurrentVal.length - 1;
        mCurrentVal[curIndex]++;
        recalculate(curIndex);
    }

    private void recalculate(int curIndex) {
        if (curIndex > 0) {
            if (mCurrentVal[curIndex] > sMAX_IN_POS) {
                mCurrentVal[curIndex] = 0;
                mCurrentVal[curIndex - 1]++;
                recalculate(curIndex - 1);
            }
        } else {
            reInit();
        }
    }
}
