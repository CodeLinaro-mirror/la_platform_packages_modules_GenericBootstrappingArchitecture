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

package com.android.gbaservice.bootstrapping;

import java.util.regex.Pattern;

/**
 * It is used to generate Nc value
 */
public class DefaultNcGenerator implements INcGenerator {
    private static final String PATTERN = "0123456789abcdef";
    private static final byte MAX_IN_POS = 15;
    private byte[] mCurrentVal;

    public DefaultNcGenerator() {
        super();
        reInit();
    }

    private void reInit() {
        this.mCurrentVal = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
    }

    /**
     * @return next valid NC
     */
    public String getNextNc() {
        calculateNext();
        String res = getStringRepresentation();
        return res;
    }

    /**
     * @param currentNc current NC value
     * @return next valid NC
     */
    public String getNextNc(final String currentNc) {
        if (currentNc == null
                || currentNc.length() != mCurrentVal.length
                || !Pattern.compile("^[0-9abcdef]{" + mCurrentVal.length + "}$").matcher(currentNc)
                .matches()) {
            throw new IllegalArgumentException("Something wrong with value of currentNc="
                    + currentNc);
        }

        for (int i = 0; i < mCurrentVal.length; i++) {
            mCurrentVal[i] = (byte) PATTERN.indexOf(currentNc.charAt(i));
        }

        calculateNext();

        String res = getStringRepresentation();
        return res;
    }

    private String getStringRepresentation() {
        StringBuilder buf = new StringBuilder();
        for (byte b : mCurrentVal) {
            buf.append(PATTERN.charAt(b));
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
            if (mCurrentVal[curIndex] > MAX_IN_POS) {
                mCurrentVal[curIndex] = 0;
                mCurrentVal[curIndex - 1]++;
                recalculate(curIndex - 1);
            }
        } else {
            reInit();
        }
    }
}
