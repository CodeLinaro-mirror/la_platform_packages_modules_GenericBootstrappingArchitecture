package com.android.gbaservice.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class FastHexTest {
    private final byte[] testDataByte = "Authentication".getBytes();

    private final String testDataString = "41757468656e7469636174696f6e";

    private FastHex mFastHex;

    @Test
    public void testToStrUp(){
        String toStrUp = mFastHex.toStrUp(testDataByte);
        assertEquals(testDataString, toStrUp);
    }

    @Test
    public void testToStrLo(){
        String toStrLo = mFastHex.toStrLo(testDataByte);
        assertEquals(testDataString, toStrLo);
    }

    @Test
    public void testMethodToBytes(){
        byte[] toBytes = mFastHex.toBytes(testDataString);
        assertEquals("Authentication", new String(toBytes));
    }
}
