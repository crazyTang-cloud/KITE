    public void testExactSizeResponseIsNotTooLarge() throws Exception {
        responseHasValidEntity();
        entityHasValidContentStream();
        inputStreamReturnsValidBytes(4);
        inputStreamReturnsEndOfStream();

        getReader();
        replayMocks();
        boolean tooLarge = impl.isResponseTooLarge();
        byte[] result = impl.getResponseBytes();
        verifyMocks();

        Assert.assertFalse(tooLarge);

        Assert.assertArrayEquals(new byte[] { 1, 1, 1, 1 }, result);
    }