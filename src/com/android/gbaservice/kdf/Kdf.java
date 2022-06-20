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

import com.android.gbaservice.BsfId;
import com.android.gbaservice.NafId;
import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.util.Arrays;

public class Kdf {
    private static final String TAG = LogTag.getTag(Kdf.class);
    public static final String STR_GBA_ME = "gba-me";

    public byte[] calculateKsNaf(final byte[] ck, final byte[] ik, final byte[] rand,
            final String impi, final NafId nafId) {
        // Ks_NAF = KDF (Ks, "gba-me", RAND, IMPI, NAF_Id); Ks = CK || IK concatenated
        GbaLog.i(TAG, "calculateKsNaf#started ==============================================");

        GbaLog.d(TAG, "calculateKsNaf# ck=" + Arrays.toString(ck) +
                ", ckHex=" + FastHex.toStrLo(ck));
        GbaLog.d(TAG, "calculateKsNaf# ik=" + Arrays.toString(ik) +
                ", ikHex=" + FastHex.toStrLo(ik));
        GbaLog.d(TAG, "calculateKsNaf# rand=" + Arrays.toString(rand) +
                ", randHex=" + FastHex.toStrLo(rand));

        final byte[] nafIdBin = nafId.getNafIdBin();

        final KdfCalculator kdfCalculator = new KdfCalculator();

        final KdfParamFc kdfParamFc = KdfParamFc.getDefaultFc();

        final KdfParamPair pair0 = KdfParamPair.create(STR_GBA_ME);
        final KdfParamPair pair1 = KdfParamPair.create(rand);
        final KdfParamPair pair2 = KdfParamPair.create(impi);
        final KdfParamPair pair3 = KdfParamPair.create(nafIdBin);

        GbaLog.d(TAG, "calculateKsNaf#   kdfParamFc=" + kdfParamFc);
        GbaLog.d(TAG, "calculateKsNaf#   pair0=" + pair0);
        GbaLog.d(TAG, "calculateKsNaf#   pair1=" + pair1);
        GbaLog.d(TAG, "calculateKsNaf#   pair2=" + pair2);
        GbaLog.d(TAG, "calculateKsNaf#   pair3=" + pair3);

        final byte[] res = kdfCalculator.calculateKdf(ck, ik, kdfParamFc, pair0, pair1, pair2,
                pair3);

        GbaLog.i(TAG, "calculateKsNaf#finished =============================================");
        return res;
    }

    public byte[] calculateTmpi(final byte[] ck, final byte[] ik, final byte[] rand,
            final String impi, final BsfId bsfId) {
        final byte[] bsfIdBin = bsfId.getBsfIdBin();

        final KdfCalculator kdfCalculator = new KdfCalculator();

        final KdfParamFc kdfParamFc = KdfParamFc.getDefaultFc();

        final KdfParamPair pair0 = KdfParamPair.create(STR_GBA_ME);
        final KdfParamPair pair1 = KdfParamPair.create(rand);
        final KdfParamPair pair2 = KdfParamPair.create(impi);
        final KdfParamPair pair3 = KdfParamPair.create(bsfIdBin);

        final byte[] res = kdfCalculator.calculateKdf(ck, ik, kdfParamFc, pair0, pair1, pair2,
                pair3);
        return res;
    }
}
