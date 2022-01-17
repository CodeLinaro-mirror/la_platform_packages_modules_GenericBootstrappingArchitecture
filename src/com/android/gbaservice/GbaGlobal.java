package com.android.gbaservice;

import com.android.gbaservice.IGbaIsim;

public final class GbaGlobal {
    private static final int MAX_SIM_SLOT = 2;
    private static int sMultiImsEnabled = -1;
    private static IGbaIsim[] sIsim;

    public static void setMultiImsEnabled(int multiImsEnabled) {
        if (sMultiImsEnabled == -1) {
            sMultiImsEnabled = multiImsEnabled;
        }
    }

    public static boolean isMultiImsEnabled() {
        return sMultiImsEnabled == 1;
    }

    public static void setIsimInterface(int slotId, IGbaIsim isim) {
        if (slotId < 0 || slotId >= MAX_SIM_SLOT) {
            return;
        }

        sIsim[slotId] = isim;
    }

    public static IGbaIsim getIsimInterface(int slotId) {
        if (slotId < 0 || slotId >= MAX_SIM_SLOT) {
            return null;
        }

        return sIsim[slotId];
    }

    static {
        sIsim = new IGbaIsim[MAX_SIM_SLOT];

        for (int i = 0; i < MAX_SIM_SLOT; i++) {
            sIsim[i] = null;
        }
    }
}
