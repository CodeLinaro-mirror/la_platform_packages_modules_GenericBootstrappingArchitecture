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

/**
 * Specifies parameters required to perform kdf calculation
 */
public class KdfParamLi extends KdfParam {
    private static final int MIN_VALUE = 1;
    private static final int MAX_VALUE = 65535;
    private static final int TRANSFER_BASE = 256;

    public KdfParamLi(final byte[] content) {
        super(content);
    }

    /**
     * It creates KDF Param
     *
     * @param value int value greater than 0, less than 65536
     * @return KdfParamLi
     */
    public static KdfParamLi create(final int value) {
        if (value < MIN_VALUE) {
            throw new IllegalArgumentException("The value must be greater than 0.");
        }
        if (value > MAX_VALUE) {
            throw new IllegalArgumentException("The value must be less than 65536.");
        }

        final byte[] content = new byte[2];
        content[1] = (byte) (value % TRANSFER_BASE);
        content[0] = (byte) (value / TRANSFER_BASE);

        final KdfParamLi res = new KdfParamLi(content);
        return res;
    }
}
