package com.android.gbaservice.kdf;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.android.gbaservice.util.FastHex;

import org.junit.Before;
import org.junit.Test;

public class ByteArrayWriterTest {
    private final byte[] item = FastHex.toBytes("6236627ed06cef960777a6e7fd78eb87");

    private final String itemString = "6236627ed06cef960777a6e7fd78eb87";

    ByteArrayWriter mByteArrayWriter;

    private final int length = 16;

    private final int wrongLength = 5;

    @Before
    public void setup() {
        mByteArrayWriter = new ByteArrayWriter(length);
    }

    @Test
    public void testGetResult() {
        mByteArrayWriter.write(item);
        byte[] result = mByteArrayWriter.getResult();
        assertEquals(itemString, FastHex.toStrLo(result));
    }

    @Test
    public void testWriteExceptionCaseForNull() {
        assertThrows(IllegalArgumentException.class, () -> {
                    mByteArrayWriter.write(null);
                });
    }

    @Test
    public void testWriteExceptionCaseForBufferOverflow() {
        ByteArrayWriter byteArrayWriter = new ByteArrayWriter(wrongLength);
        assertThrows(IllegalStateException.class, () -> {
                    byteArrayWriter.write(item);
                });
    }
}
