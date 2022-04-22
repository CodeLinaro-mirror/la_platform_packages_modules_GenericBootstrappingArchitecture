package com.android.gbaservice.kdf;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.android.gbaservice.util.FastHex;

import org.junit.Test;

public class HmacSha256CalculatorTest {

    private final byte[] mParamKeyInByte = FastHex.toBytes("6236627ed06cef960777a6e7fd78eb87");

    private final byte[] mParamS = FastHex.toBytes("6dce51b1cc879427976a5131741c6e6e");

    private final String response =
            "1d4d0c0e29c8a12fd02632813d2823d4c779e091be2efe76db00bef3582f98fb";

    private HmacSha256Calculator mHmacSha256Calculator;

    @Test
    public void testCalculate() {
        mHmacSha256Calculator = new HmacSha256Calculator(mParamKeyInByte, mParamS);
        byte[] res = mHmacSha256Calculator.calculate();
        assertEquals(response, FastHex.toStrLo(res));
    }

    @Test
    public void testCalculateExceptionCaseForParamKeyInByte() {
        mHmacSha256Calculator = new HmacSha256Calculator(null, mParamS);
        assertThrows(IllegalStateException.class, () -> {
                    mHmacSha256Calculator.calculate();
                });
    }

    @Test
    public void testCalculateExceptionCaseForParamS() {
        mHmacSha256Calculator = new HmacSha256Calculator(mParamKeyInByte, null);
        assertThrows(IllegalStateException.class, () -> {
                    mHmacSha256Calculator.calculate();
                });
    }
}
