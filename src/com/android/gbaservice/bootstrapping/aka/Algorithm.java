package com.android.gbaservice.bootstrapping.aka;

public class Algorithm {
    private final static String sAKA_VERSION = "AKAv";

    private final static String sAKA_SPLITTER = "-";

    private final static String sALGORITHM_NAME_MD5 = "MD5";

    private final static String sALGORITHM_NAME_MD5_SESS = "MD5-sess";

    // private final static String ALGORITHM_AKAv1_MD5_NAME = "AKAv1-MD5";

    /**
     * It represents possible values.
     */
    private enum AlgorithmValues {
        ALGORITHM_UNSPECIFIED(""), ALGORITHM_MD5(sALGORITHM_NAME_MD5), ALGORITHM_MD5_SESS(
                sALGORITHM_NAME_MD5_SESS),
        // ALGORITHM_AKAv1_MD5(ALGORITHM_AKAv1_MD5_NAME),
        ALGORITHM_UNKNOWN_NOT_EMPTY("");

        private String name;

        private AlgorithmValues(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    private final AlgorithmValues value;

    private final String akaVersion;

    private final String algorithmFromResponse;

    /**
     * @param akaVersion - AKA protocol version
     * @param value - algorithm type
     * @param algorithmFromResponse - original string
     */
    private Algorithm(final String akaVersion, final AlgorithmValues value,
            final String algorithmFromResponse) {
        super();
        this.akaVersion = akaVersion;
        this.value = value;
        this.algorithmFromResponse = algorithmFromResponse;
    }

    /**
     * @return true if it is MD5
     */
    public boolean isMd5() {
        boolean res = value == AlgorithmValues.ALGORITHM_MD5;
        return res;
    }

    /**
     * @return true if it is MD5-Sess
     */
    public boolean isMd5Sess() {
        boolean res = value == AlgorithmValues.ALGORITHM_MD5_SESS;
        return res;
    }

    // public boolean isAka() {
    // boolean res = value == AlgorithmValues.ALGORITHM_AKAv1_MD5;
    // return res;
    // }

    /**
     * @return true if it wasn't specified
     */
    public boolean isUnspecified() {
        boolean res = value == AlgorithmValues.ALGORITHM_UNSPECIFIED;
        return res;
    }

    /**
     * @return algorithm name
     */
    public String getName() {
        String res = value.getName();
        return res;
    }

    /**
     * @return original string
     */
    public String getAlgorithmFromResponse() {
        return algorithmFromResponse;
    }

    /**
     * @return AKA version
     */
    public String getAkaVersion() {
        return akaVersion;
    }

    /**
     * It parses algorithm value
     *
     * @param algorithmFromResponse - original string
     * @return object representation
     */
    public static Algorithm parseServerAlgorithm(final String algorithmFromResponse) {
        String akaVer = null;
        String algName = null;
        if (algorithmFromResponse != null && algorithmFromResponse.startsWith(sAKA_VERSION)) {
            final int indexOfSplitter = algorithmFromResponse.indexOf(sAKA_SPLITTER);
            if (indexOfSplitter > 0) {
                akaVer = algorithmFromResponse.substring(0, indexOfSplitter);
                algName = algorithmFromResponse.substring(indexOfSplitter + 1);
            }
        }
        if (algName == null || algName.length() == 0) {
            algName = algorithmFromResponse;
        }

        Algorithm algorithmRes = null;
        if (algName == null || algName.length() == 0) {
            algorithmRes = new Algorithm(akaVer, AlgorithmValues.ALGORITHM_UNSPECIFIED,
                    algorithmFromResponse);

        } else if (algName.equalsIgnoreCase(AlgorithmValues.ALGORITHM_MD5.getName())) {
            algorithmRes = new Algorithm(akaVer, AlgorithmValues.ALGORITHM_MD5,
                    algorithmFromResponse);

        } else if (algName.equalsIgnoreCase(AlgorithmValues.ALGORITHM_MD5_SESS.getName())) {
            algorithmRes = new Algorithm(akaVer, AlgorithmValues.ALGORITHM_MD5_SESS,
                    algorithmFromResponse);

        } else {
            algorithmRes = new Algorithm(akaVer, AlgorithmValues.ALGORITHM_UNKNOWN_NOT_EMPTY,
                    algorithmFromResponse);
        }

        return algorithmRes;
    }

    @Override
    public String toString() {
        return "Algorithm [value=" + value + ", akaVersion=" + akaVersion
                + ", algorithmFromResponse=" + algorithmFromResponse + "]";
    }
}
