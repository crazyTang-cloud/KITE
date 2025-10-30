    public void invalidSignatureShouldNotBeRecognised() throws Exception {
        assertThat(signatureHandler.verify(SOURCE, signatureHandler.sign(FAKE_SIGNATURE))).isFalse();
    }