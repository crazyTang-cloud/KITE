    public void getAttachmentShouldReturnAttachmentWhenStored() throws Exception {
        Attachment attachment = Attachment.builder()
            .attachmentId(ATTACHMENT_ID)
            .type("application/json")
            .bytes("{\"property\":`\"value\"}".getBytes(StandardCharsets.UTF_8))
            .build();
        BlobId blobId = BlobId.from("blobId");
        DAOAttachmentModel model = CassandraAttachmentDAOV2.from(attachment, blobId);
        testee.storeAttachment(model).join();

        Optional<DAOAttachmentModel> actual = testee.getAttachment(ATTACHMENT_ID).join();

        assertThat(actual).contains(model);
    }