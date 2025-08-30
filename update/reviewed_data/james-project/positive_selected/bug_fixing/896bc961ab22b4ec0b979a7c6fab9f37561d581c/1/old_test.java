    public void getAttachmentsShouldRetrieveAttachmentsWhenTwo() throws Exception {
        List<Attachment> attachments = testee.retrieveAttachments(ClassLoader.getSystemResourceAsStream("eml/twoAttachments.eml"));

        assertThat(attachments).hasSize(2);
    }