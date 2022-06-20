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

package com.android.gbaservice.kdf;

public class KdfParamPair {
    private final KdfParamPi mKDF_PI;
    private final KdfParamLi mKDF_LI;

    /**
     * @param kdfParamPi Pi parameter
     * @param kdfParamLi Li parameter
     */
    public KdfParamPair(final KdfParamPi kdfParamPi, final KdfParamLi kdfParamLi) {
        this.mKDF_PI = kdfParamPi;
        this.mKDF_LI = kdfParamLi;
    }

    /**
     * @return Pi parameter
     */
    public KdfParamPi getKdfParamPi() {
        return mKDF_PI;
    }

    /**
     * @return Li parameter
     */
    public KdfParamLi getKdfParamLi() {
        return mKDF_LI;
    }

    /**
     * It creates new pair for KDF
     *
     * @param param i parameter
     * @return new instance of pair
     */
    public static KdfParamPair create(final String param) {
        if (param == null) {
            throw new IllegalArgumentException("The param must be not null.");
        }

        final KdfParamUtf8Encoder utf8Encoder = new KdfParamUtf8Encoder();

        final byte[] content = utf8Encoder.getUtf8Bytes(param);

        final KdfParamPair pair = create(content);
        return pair;
    }

    /**
     * It creates new pair for KDF
     *
     * @param content i parameter
     * @return new instance of pair
     */
    public static KdfParamPair create(final byte[] content) {
        if (content == null) {
            throw new IllegalArgumentException("The content must be not null.");
        }

        final KdfParamPi Pi = new KdfParamPi(content);
        final KdfParamLi Li = KdfParamLi.create(content.length);

        final KdfParamPair pair = new KdfParamPair(Pi, Li);
        return pair;
    }
}
