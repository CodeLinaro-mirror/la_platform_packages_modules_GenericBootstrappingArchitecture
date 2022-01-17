package com.android.gbaservice.util;

public class LogTag {
    public static final String SERVICE = "GBA";

    /**
     * It is common prefix for all GBA service logs
     */
    public static final String LOGS_SERVICE_PREFIX = SERVICE + "     ";

    /**
     * It obtains logging TAG.
     *
     * @param thisInst - a reference to an object
     * @return new TAG
     */
    public static String getTag(final Object thisInst) {
        String tag = LOGS_SERVICE_PREFIX;

        if (thisInst != null) {
            final Class<? extends Object> thisInstClass = thisInst.getClass();
            final String fullClassName = thisInstClass.getName();
            final String className = getClassName(fullClassName);
            tag += className;
        }

        return tag;
    }

    /**
     * It obtains logging TAG.
     *
     * @param classRef - a reference to a class
     * @return new TAG
     */
    public static String getTag(final Class<? extends Object> classRef) {
        String tag = LOGS_SERVICE_PREFIX;

        if (classRef != null) {
            final String fullClassName = classRef.getName();
            final String className = getClassName(fullClassName);
            tag += className;
        }

        return tag;
    }

    /**
     * It obtains class name from full path
     *
     * @param fullName - full class name
     * @return class name without path
     */
    private static String getClassName(final String fullName) {
        String className = "";
        if (fullName != null) {
            final int lastDotIndex = fullName.lastIndexOf('.');
            className = fullName.substring(lastDotIndex + 1);
        }
        return className;
    }
}
