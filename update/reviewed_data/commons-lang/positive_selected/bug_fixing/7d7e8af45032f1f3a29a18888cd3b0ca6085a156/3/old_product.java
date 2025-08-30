    public static boolean getBoolean(final String key, final boolean defaultIfAbsent) {
        final String str = getProperty(key);
        return str == null ? defaultIfAbsent : Boolean.parseBoolean(str);
    }