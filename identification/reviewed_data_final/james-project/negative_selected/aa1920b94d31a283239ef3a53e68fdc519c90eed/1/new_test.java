    public void sizeOfNilAnnotationShouldBeZero() throws Exception {
        MailboxAnnotation mailboxAnnotation = MailboxAnnotation.nil(ANNOTATION_KEY);

        assertThat(mailboxAnnotation.size()).isEqualTo(0);
    }