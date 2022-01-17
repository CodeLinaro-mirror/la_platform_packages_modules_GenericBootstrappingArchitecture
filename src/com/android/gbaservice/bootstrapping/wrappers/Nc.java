package com.android.gbaservice.bootstrapping.wrappers;

import com.android.gbaservice.bootstrapping.DefaultNcGenerator;
import com.android.gbaservice.bootstrapping.INcGenerator;

public class Nc {
    private final String mNC_VALUE;

    private Nc(String value) {
        super();
        this.mNC_VALUE = value;
    }

    public String getValue() {
        return mNC_VALUE;
    }

    /**
     * @param val
     * @return new instance of nc
     */
    public static Nc create(final String val) {
        final Nc nextNc = new Nc(val);
        return nextNc;
    }

    /**
     * @return new instance of nc
     */
    public static Nc createNext() {
        final INcGenerator ncGenerator = new DefaultNcGenerator();

        final String nCvalue = ncGenerator.getNextNc();

        final Nc nextNc = new Nc(nCvalue);
        return nextNc;
    }

    /**
     * @param nc
     * @return new instance of nc
     */
    public static Nc createNext(final Nc nc) {
        if (nc == null) {
            return createNext();
        }

        final INcGenerator ncGenerator = new DefaultNcGenerator();

        final String nCvalue = ncGenerator.getNextNc(nc.getValue());

        final Nc nextNc = new Nc(nCvalue);
        return nextNc;
    }

    @Override
    public String toString() {
        return "Nc [value=" + mNC_VALUE + "]";
    }
}
