    public void testPercentDecodingWithTooShortMessage() throws Exception {
        Assertions.assertThrows(DecoderException.class, () ->
                new HttpRFC7578Multipart.PercentCodec().decode("%".getBytes()));
    }