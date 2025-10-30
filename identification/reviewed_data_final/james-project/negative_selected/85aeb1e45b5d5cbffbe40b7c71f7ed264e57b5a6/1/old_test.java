    public void generateAttachmentAccessTokenShouldThrowWhenUsernameIsNull() throws Exception {
        assertThatThrownBy(() -> toKenFactory.generateAttachmentAccessToken(null, "blobId"))
            .isInstanceOf(NullPointerException.class);
    }