package com.android.gbaservice.kdf;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import com.android.gbaservice.BsfId;
import com.android.gbaservice.NafId;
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
public class KdfTest {
    private final static String sSTR_GBA_ME = "gba-me";

    private final static String sSTR_GBA_U = "gba-u";

    private final byte[] ck = FastHex.toBytes("6236627ed06cef960777a6e7fd78eb87");

    private final byte[] ik = FastHex.toBytes("6dce51b1cc879427976a5131741c6e6e");

    private final byte[] rand = FastHex.toBytes("ead2a0ef85de7a87ecc2a2facb735cf0");

    private final String impi = "405861091690343@ims.mnc861.mcc405.3gppnetwork.org";

    private final byte[] nafIdByte
            = FastHex.toBytes("6e6166312e6f70657261746f722e636f6d0000000000");

    private final byte[] bsfIdByte
            = FastHex.toBytes("6273662e696d732e6d6e633836312e6d63633430352e7075622e336770706e6574776f726b2e6f72670000000000");

    private final String SUCCESS_RESPONSE_KsNaf
            = "d53e0fc982b594296101dfd7fd4779f9fda9b25af1f3363fa33d864479162bc3";

    private final String SUCCESS_RESPONSE_TMPI
            = "86aba8a8ea46ca2215534662d6ac1bbf1e27ce5db1f7effb70af46a05d08059b";

    private Kdf kdf;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        kdf = new Kdf();
    }

    @Test
    public void testCalculateKsNaf() {
        byte[] res = kdf.calculateKsNaf(ck, ik, rand, impi, new NafId(nafIdByte));
        Assert.assertEquals(SUCCESS_RESPONSE_KsNaf, FastHex.toStrLo(res));
    }

    @Test
    public void testCalculateTmpi() {
        byte[] res = kdf.calculateTmpi(ck, ik, rand, impi, new BsfId(bsfIdByte));
        Assert.assertEquals(SUCCESS_RESPONSE_TMPI, FastHex.toStrLo(res));
    }
}
