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

package com.android.gbaservice.bootstrapping.aka;

import android.text.TextUtils;

/**
 * This class returns the Algorithm which is used and the version if required
 * This class also provides algorithm parsed from the server response
 */
public class Algorithm {
    private static final String AKA_VERSION = "AKAv";
    private static final String AKA_SPLITTER = "-";
    private static final String ALGORITHM_NAME_MD5 = "MD5";
    private static final String ALGORITHM_NAME_MD5_SESS = "MD5-sess";

    /**
     * It represents possible values.
     */
    private enum AlgorithmValues {
        ALGORITHM_UNSPECIFIED(""),
        ALGORITHM_MD5(ALGORITHM_NAME_MD5),
        ALGORITHM_MD5_SESS(ALGORITHM_NAME_MD5_SESS),
        ALGORITHM_UNKNOWN_NOT_EMPTY("UNSUPPORTED");

        private final String mName;

        AlgorithmValues(String name) {
            this.mName = name;
        }

        public String getName() {
            return mName;
        }
    }

    private final AlgorithmValues mValue;

    private final String mAkaVersion;

    private final String mAlgorithmFromResponse;

    /**
     * @param akaVersion AKA protocol version
     * @param value algorithm type
     * @param algorithmFromResponse original string
     */
    private Algorithm(final String akaVersion, final AlgorithmValues value,
            final String algorithmFromResponse) {
        super();
        this.mAkaVersion = akaVersion;
        this.mValue = value;
        this.mAlgorithmFromResponse = algorithmFromResponse;
    }

    /**
     * @return true if it is MD5
     */
    public boolean isMd5() {
        return mValue == AlgorithmValues.ALGORITHM_MD5;
    }

    /**
     * @return true if it is MD5-Sess
     */
    public boolean isMd5Sess() {
        return mValue == AlgorithmValues.ALGORITHM_MD5_SESS;
    }

    /**
     * @return true if it wasn't specified
     */
    public boolean isUnspecified() {
        return mValue == AlgorithmValues.ALGORITHM_UNSPECIFIED;
    }

    /**
     * @return algorithm name
     */
    public String getName() {
        return mValue.getName();
    }

    /**
     * @return original string
     */
    public String getAlgorithmFromResponse() {
        return mAlgorithmFromResponse;
    }

    /**
     * It parses algorithm value
     *
     * @param algorithm Algorithms received from response
     * @return object representation
     */
    public static Algorithm parseServerAlgorithm(final String algorithm) {
        String akaVersion = null;
        String algName = null;

        if (algorithm != null && algorithm.startsWith(AKA_VERSION)) {
            final int indexOfSplitter = algorithm.indexOf(AKA_SPLITTER);
            if (indexOfSplitter > 0) {
                akaVersion = algorithm.substring(0, indexOfSplitter);
                algName = algorithm.substring(indexOfSplitter + 1);
            }
        }

        if (TextUtils.isEmpty(algName)) {
            algName = algorithm;
        }

        if (TextUtils.isEmpty(algName)) {
            return new Algorithm(akaVersion, AlgorithmValues.ALGORITHM_UNSPECIFIED, algorithm);
        }

        if (algName.equalsIgnoreCase(AlgorithmValues.ALGORITHM_MD5_SESS.getName())) {
            return new Algorithm(akaVersion, AlgorithmValues.ALGORITHM_MD5_SESS, algorithm);
        }

        return new Algorithm(akaVersion, AlgorithmValues.ALGORITHM_MD5, algorithm);
    }

    @Override
    public String toString() {
        return "Algorithm [value=" + mValue + ", akaVersion=" + mAkaVersion
                + ", algorithmFromResponse=" + mAlgorithmFromResponse + "]";
    }
}
