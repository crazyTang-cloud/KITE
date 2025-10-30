    public void forPayloadAndTypeShouldCalculateTheUnderlyingSha1() {
        AttachmentId attachmentId = AttachmentId.forPayloadAndType("payload".getBytes(), "text/plain");
        String expectedId = "826b0786f04e07525a36be70f84c647af7b73059";
        assertThat(attachmentId.getId()).isEqualTo(expectedId);
    }