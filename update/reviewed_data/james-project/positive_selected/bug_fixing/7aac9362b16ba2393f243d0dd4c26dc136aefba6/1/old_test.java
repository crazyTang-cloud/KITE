    public void testEncode() throws Exception {
        encoder.encode(response, composer, new FakeImapSession());
        assertThat(writer.getString()).isEqualTo("* SEARCH 1 4 9 16\r\n");
    }