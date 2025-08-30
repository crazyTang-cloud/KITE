    public void testContentTypeId() {
        assertThat(avroSerialization.getContentTypeId(), is((byte) 10));
    }