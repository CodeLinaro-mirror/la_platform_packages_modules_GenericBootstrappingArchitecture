package com.android.gbaservice.kdf;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import com.android.gbaservice.util.FastHex;

import java.io.IOException;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(JUnit4.class)
public class KdfCalculatorTest {

    private final static String sSTR_GBA_ME = "gba-me";

    private final static String sSTR_GBA_U = "gba-u";

    private final byte[] ck = FastHex.toBytes("6236627ed06cef960777a6e7fd78eb87");

    private final byte[] ik = FastHex.toBytes("6dce51b1cc879427976a5131741c6e6e");

    private final byte[] rand = FastHex.toBytes("ead2a0ef85de7a87ecc2a2facb735cf0");

    private final String impi = "405861091690343@ims.mnc861.mcc405.3gppnetwork.org";

    private final byte[] nafIdByte
            = FastHex.toBytes("6e6166312e6f70657261746f722e636f6d0000000000");

    @Mock private KdfParamFc kdfParamFc;

    private KdfParamPair pair0;

    private KdfParamPair pair1;

    private KdfParamPair pair2;

    private KdfParamPair pair3;

    @Mock private KdfParam kdfParam;

    @Mock private KdfCalculator kdfCalculator;

    private final String SUCCESS_RESPONSE
            = "d53e0fc982b594296101dfd7fd4779f9fda9b25af1f3363fa33d864479162bc3";

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        kdfCalculator= new KdfCalculator();
        kdfParamFc = KdfParamFc.getDefaultFc();
        pair0 = KdfParamPair.create(sSTR_GBA_ME);
        pair1 = KdfParamPair.create(rand);
        pair2 = KdfParamPair.create(impi);
        pair3 = KdfParamPair.create(nafIdByte);
    }

    @Test
    public void testCalculateKdf() {
        byte[] res = kdfCalculator.calculateKdf(ck, ik, kdfParamFc, pair0, pair1, pair2,
                pair3);
        Assert.assertEquals(SUCCESS_RESPONSE, FastHex.toStrLo(res));
    }

    @Test
    public void testCalculateKdfException() {
        Assert.assertThrows(IllegalArgumentException.class, () -> {
                kdfCalculator.calculateKdf(ck, ik, null, pair0, pair1, pair2, pair3);});
    }
}
