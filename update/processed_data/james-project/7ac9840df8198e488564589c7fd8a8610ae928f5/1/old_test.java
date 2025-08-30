    public void newInstanceShouldThrowsExceptionWhenKeyContainsAsterisk() throws Exception {
        MailboxAnnotation.newInstance(buildAnnotationKey(ASTERISK_CHARACTER), ANNOTATION_VALUE);
    }