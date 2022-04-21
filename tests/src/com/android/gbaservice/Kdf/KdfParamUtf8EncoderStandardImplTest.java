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
public class KdfParamUtf8EncoderStandardImplTest {

    private final static String UTF8 = "UTF-8";

    private final static String str = "naf1.operator.com";

    private final String SUCCESS_UTF8_BYTES = "6e6166312e6f70657261746f722e636f6d";

    private KdfParamUtf8EncoderStandardImpl mUtf8Encoder;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        mUtf8Encoder = new KdfParamUtf8EncoderStandardImpl();
    }

    @Test
    public void testGetUtf8Bytes() {
        byte[] result = mUtf8Encoder.getUtf8Bytes(str);
        Assert.assertEquals(SUCCESS_UTF8_BYTES, FastHex.toStrLo(result));
    }
}
