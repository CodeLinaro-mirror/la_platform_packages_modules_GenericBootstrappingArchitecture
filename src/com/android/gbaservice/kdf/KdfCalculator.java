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

import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

/**
 * This class handled the calculation part of ksNaf key
 * The result is then forwarded to the Kdf.java file
 */
public class KdfCalculator {
    private static final String TAG = LogTag.getTag(KdfCalculator.class);

    /**
     * It calculates KDF
     *
     * @param ck CK key part
     * @param ik IK key part
     * @param kdfParamFc FC parameter
     * @param kdfParamPairs parameter pairs
     * @return KDF result
     */
    public byte[] calculateKdf(final byte[] ck, final byte[] ik, final KdfParamFc kdfParamFc,
            final KdfParamPair... kdfParamPairs) {
        final byte[] ks = calculateKs(ck, ik);

        final byte[] paramKey = ks;
        final byte[] paramS = calculateS(kdfParamFc, kdfParamPairs);

        GbaLog.d(TAG, "calculateKdf#   paramKeyHex=" + FastHex.toStrLo(paramKey));
        GbaLog.d(TAG, "calculateKdf#   paramSHex=" + FastHex.toStrLo(paramS));

        final HmacSha256Calculator hmacSha256Calculator = new HmacSha256Calculator(paramKey,
                paramS);

        final byte[] kdfResult = hmacSha256Calculator.calculate();
        return kdfResult;
    }

    /**
     * It calculates Ks according to 3GPP TS 33.220
     *
     * @param ck CK key part
     * @param ik IK key part
     * @return Ks
     */
    private byte[] calculateKs(final byte[] ck, final byte[] ik) {

        final int ksLen = ck.length + ik.length;

        final ByteArrayWriter byteArrayWriter = new ByteArrayWriter(ksLen);

        byteArrayWriter.write(ck);
        byteArrayWriter.write(ik);

        final byte[] ks = byteArrayWriter.getResult();
        return ks;
    }

    /**
     * It calculates S according to 3GPP TS 33.220
     *
     * @param kdfParamFc FC parameter
     * @param kdfParamPairs parameter pairs [Pi, Li]
     * @return S
     */
    private byte[] calculateS(final KdfParamFc kdfParamFc, final KdfParamPair... kdfParamPairs) {

        if (kdfParamFc == null) {
            throw new IllegalArgumentException("The kdfParamFc must be not null.");
        }
        if (kdfParamPairs == null) {
            throw new IllegalArgumentException("The kdfParamPairs must be not null.");
        }

        int sLen = 0;
        sLen += kdfParamFc.getByteLength();
        for (KdfParamPair pair : kdfParamPairs) {

            final KdfParamPi pi = pair.getKdfParamPi();
            sLen += pi.getByteLength();

            final KdfParamLi li = pair.getKdfParamLi();
            sLen += li.getByteLength();
        }

        final ByteArrayWriter byteArrayWriter = new ByteArrayWriter(sLen);
        byteArrayWriter.write(kdfParamFc.getByteContent());
        for (KdfParamPair pair : kdfParamPairs) {

            final KdfParamPi pi = pair.getKdfParamPi();
            byteArrayWriter.write(pi.getByteContent());

            final KdfParamLi li = pair.getKdfParamLi();
            byteArrayWriter.write(li.getByteContent());
        }

        final byte[] s = byteArrayWriter.getResult();
        return s;
    }
}
