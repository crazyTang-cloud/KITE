    public void forPayloadShouldHashEmptyArray() {
        CassandraBlobId blobId = CassandraBlobId.forPayload(new byte[0]);

        assertThat(blobId.asString()).isEqualTo("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855");
    }