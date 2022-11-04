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
        ALGORITHM_UNKNOWN_NOT_EMPTY("");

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
        boolean res = mValue == AlgorithmValues.ALGORITHM_MD5;
        return res;
    }

    /**
     * @return true if it is MD5-Sess
     */
    public boolean isMd5Sess() {
        boolean res = mValue == AlgorithmValues.ALGORITHM_MD5_SESS;
        return res;
    }

    /**
     * @return true if it wasn't specified
     */
    public boolean isUnspecified() {
        boolean res = mValue == AlgorithmValues.ALGORITHM_UNSPECIFIED;
        return res;
    }

    /**
     * @return algorithm name
     */
    public String getName() {
        String res = mValue.getName();
        return res;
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
     * @param algorithmFromResponse original string
     * @return object representation
     */
    public static Algorithm parseServerAlgorithm(final String algorithmFromResponse) {
        String akaVer = null;
        String algName = null;
        if (algorithmFromResponse != null && algorithmFromResponse.startsWith(AKA_VERSION)) {
            final int indexOfSplitter = algorithmFromResponse.indexOf(AKA_SPLITTER);
            if (indexOfSplitter > 0) {
                akaVer = algorithmFromResponse.substring(0, indexOfSplitter);
                algName = algorithmFromResponse.substring(indexOfSplitter + 1);
            }
        }
        if (algName == null || algName.length() == 0) {
            algName = algorithmFromResponse;
        }

        Algorithm algorithmRes = null;
        if (algName == null || algName.length() == 0) {
            algorithmRes = new Algorithm(akaVer, AlgorithmValues.ALGORITHM_UNSPECIFIED,
                    algorithmFromResponse);

        } else if (algName.equalsIgnoreCase(AlgorithmValues.ALGORITHM_MD5.getName())) {
            algorithmRes = new Algorithm(akaVer, AlgorithmValues.ALGORITHM_MD5,
                    algorithmFromResponse);

        } else if (algName.equalsIgnoreCase(AlgorithmValues.ALGORITHM_MD5_SESS.getName())) {
            algorithmRes = new Algorithm(akaVer, AlgorithmValues.ALGORITHM_MD5_SESS,
                    algorithmFromResponse);

        } else {
            algorithmRes = new Algorithm(akaVer, AlgorithmValues.ALGORITHM_UNKNOWN_NOT_EMPTY,
                    algorithmFromResponse);
        }

        return algorithmRes;
    }

    @Override
    public String toString() {
        return "Algorithm [value=" + mValue + ", akaVersion=" + mAkaVersion
                + ", algorithmFromResponse=" + mAlgorithmFromResponse + "]";
    }
}
