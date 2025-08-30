    public static MailboxAnnotation newInstance(String key, String value) {
        return new MailboxAnnotation(key, Optional.of(value));
    }