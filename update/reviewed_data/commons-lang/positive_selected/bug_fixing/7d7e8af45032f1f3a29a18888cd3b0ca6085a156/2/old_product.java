    public static long getLong(final String key, final long defaultIfAbsent) {
        final String str = getProperty(key);
        return str == null ? defaultIfAbsent : Long.parseLong(str);
    }