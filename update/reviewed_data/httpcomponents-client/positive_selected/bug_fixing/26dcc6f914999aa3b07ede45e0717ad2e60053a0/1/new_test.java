    public void testPercentDecodingWithTooShortMessage() throws Exception {
        Assertions.assertThrows(java.lang.IllegalArgumentException.class, () ->
                new HttpRFC7578Multipart.PercentCodec().decode("%".getBytes()));
    }