package com.android.gbaservice.bootstrapping.wrappers;

import static org.junit.Assert.assertEquals;

import com.android.gbaservice.util.FastHex;

import org.junit.Before;
import org.junit.Test;

public class AutsTest {
    private byte[] autsBin = FastHex.toBytes("Authentication");

    private final String autsBinBase64Encoding = "n+/f78rv7w==";

    private Auts mAuts;

    @Before
    public void setUp() {
        mAuts = new Auts(autsBin);
    }

    @Test
    public void testGetAutsBin() {
        assertEquals(autsBin, mAuts.getAutsBin());
    }

    @Test
    public void testGetAutsHeaderParameterBase64() {
        assertEquals(autsBinBase64Encoding, mAuts.getAutsHeaderParameterBase64());
    }
}
