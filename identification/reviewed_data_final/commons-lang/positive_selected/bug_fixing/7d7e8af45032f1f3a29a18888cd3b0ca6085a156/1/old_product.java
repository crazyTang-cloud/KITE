    public static int getInt(final String key, final int defaultIfAbsent) {
        final String str = getProperty(key);
        return str == null ? defaultIfAbsent : Integer.parseInt(str);
    }