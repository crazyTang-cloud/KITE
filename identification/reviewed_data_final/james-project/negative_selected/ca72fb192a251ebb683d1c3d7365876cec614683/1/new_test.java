    public void buildWithNullSignatureShouldThrow() {
        assertThatThrownBy(() -> AttachmentAccessToken.builder()
            .username(USERNAME)
            .blobId(BLOB_ID)
            .expirationDate(EXPIRATION_DATE)
            .signature(null)
            .build()
        ).isInstanceOf(NullPointerException.class);
    }