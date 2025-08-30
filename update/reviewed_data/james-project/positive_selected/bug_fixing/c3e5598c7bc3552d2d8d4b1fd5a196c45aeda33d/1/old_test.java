    public void getAttachmentShouldReturnEmptyWhenAbsent() {
        Optional<DAOAttachmentModel> attachment = testee.getAttachment(ATTACHMENT_ID).join();

        assertThat(attachment).isEmpty();
    }