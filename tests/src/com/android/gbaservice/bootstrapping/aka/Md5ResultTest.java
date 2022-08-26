package com.android.gbaservice.bootstrapping.aka;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.android.gbaservice.util.FastHex;

import org.junit.Before;
import org.junit.Test;

public class Md5ResultTest {
    private static final String DUMMY_STRING = "6ed1bfdde22b442ce490003fff3f6ad4";

    private final byte[] mDigestBytes = FastHex.toBytes(DUMMY_STRING);

    private Md5Result mMd5Result;

    @Before
    public void setUp() {
        mMd5Result = new Md5Result(mDigestBytes);
    }

    @Test
    public void testGetBytesRepresentation() {
        assertEquals(mDigestBytes, mMd5Result.getBytesRepresentation());
    }

    @Test
    public void testGetHexRepresentation() {
        assertEquals(DUMMY_STRING, mMd5Result.getHexRepresentation());
    }

    @Test
    public void testMd5ResultNullException() {
        assertThrows(IllegalArgumentException.class, () -> new Md5Result(null));
    }

    @Test
    public void testMd5ResultException() {
        String invalidString = "Authentication";
        byte[] digestBytesException = FastHex.toBytes(invalidString);
        assertThrows(IllegalArgumentException.class, () -> new Md5Result(digestBytesException));
    }
}
