    public static MailboxAnnotation newInstance(MailboxAnnotationKey key, String value) {
        return new MailboxAnnotation(key, Optional.of(value));
    }