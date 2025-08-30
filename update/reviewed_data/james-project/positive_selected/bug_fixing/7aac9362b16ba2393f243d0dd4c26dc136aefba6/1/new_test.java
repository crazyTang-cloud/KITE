    public void testEncode() throws Exception {
        encoder.encode(response, composer);
        assertThat(writer.getString()).isEqualTo("* SEARCH 1 4 9 16\r\n");
    }