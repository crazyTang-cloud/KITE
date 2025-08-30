    public static String getUserName(final Supplier<String> defaultValue) {
        return getProperty(USER_NAME, defaultValue);
    }