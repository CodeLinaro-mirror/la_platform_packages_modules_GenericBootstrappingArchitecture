package com.android.gbaservice.telephony;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class GbaBootstrappingRespImplTest {
    private final byte[] auts = new byte[] {
                101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112
            };

    private final byte[] res = new byte[] {
                101, 102, 103, 104, 105, 106, 109, 110, 111, 112, 113, 114
            };

    private GbaBootstrappingRespImpl mGbaBootstrappingRespImpl;

    @Before
    public void setUp() {
        mGbaBootstrappingRespImpl = new GbaBootstrappingRespImpl(auts, res);
    }

    @Test
    public void testGetAuts() {
        assertEquals(auts, mGbaBootstrappingRespImpl.getAuts());
    }

    @Test
    public void testGetRes() {
        assertEquals(res, mGbaBootstrappingRespImpl.getRes());
    }
}
