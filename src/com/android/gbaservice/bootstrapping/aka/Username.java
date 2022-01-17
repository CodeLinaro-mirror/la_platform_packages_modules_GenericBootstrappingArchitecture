package com.android.gbaservice.bootstrapping.aka;

import com.android.gbaservice.bootstrapping.wrappers.Tmpi;

public class Username {
    private boolean mbTmpiBased;

    private String mValue;

    /**
     * @param impi - IMPI
     */
    public Username(final String impi) {
        super();
        reInitImpi(impi);
    }

    /**
     * @param tmpi - TMPI
     */
    public Username(final Tmpi tmpi) {
        super();
        reInitTmpi(tmpi);
    }

    /**
     * re-initialization from IMPI
     *
     * @param impi - IMPI
     */
    public void reInitImpi(final String impi) {
        mbTmpiBased = false;
        mValue = impi;
    }

    /**
     * re-initialization from TMPI
     *
     * @param tmpi - TMPI
     */
    public void reInitTmpi(final Tmpi tmpi) {
        mbTmpiBased = true;
        mValue = tmpi.getTmpi();
    }

    /**
     * @return true if it is TMPI
     */
    public boolean isTmpiBased() {
        return mbTmpiBased;
    }

    /**
     * @return value
     */
    public String getValue() {
        return mValue;
    }

    @Override
    public String toString() {
        return "Username [tmpiBased=" + mbTmpiBased + ", value=" + mValue + "]";
    }
}
