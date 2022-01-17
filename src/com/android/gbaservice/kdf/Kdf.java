package com.android.gbaservice.kdf;

import com.android.gbaservice.BsfId;
import com.android.gbaservice.NafId;
import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import java.util.Arrays;

public class Kdf {
    private final static String TAG = LogTag.getTag(Kdf.class);

    public final static String sSTR_GBA_ME = "gba-me";

    public final static String sSTR_GBA_U = "gba-u";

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
        GbaLog.d(TAG, "calculateKsNaf#   impi=" + impi);
        GbaLog.d(TAG, "calculateKsNaf#   nafId=" + nafId);

        final byte[] nafIdBin = nafId.getNafIdBin();

        final KdfCalculator kdfCalculator = new KdfCalculator();

        final KdfParamFc kdfParamFc = KdfParamFc.getDefaultFc();

        final KdfParamPair pair0 = KdfParamPair.create(sSTR_GBA_ME);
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
        GbaLog.i(TAG, "calculateTmpi#started");

        final byte[] bsfIdBin = bsfId.getBsfIdBin();

        final KdfCalculator kdfCalculator = new KdfCalculator();

        final KdfParamFc kdfParamFc = KdfParamFc.getDefaultFc();

        final KdfParamPair pair0 = KdfParamPair.create(sSTR_GBA_ME);
        final KdfParamPair pair1 = KdfParamPair.create(rand);
        final KdfParamPair pair2 = KdfParamPair.create(impi);
        final KdfParamPair pair3 = KdfParamPair.create(bsfIdBin);

        final byte[] res = kdfCalculator.calculateKdf(ck, ik, kdfParamFc, pair0, pair1, pair2,
                pair3);

        GbaLog.i(TAG, "calculateTmpi#finished");
        return res;
    }
}
