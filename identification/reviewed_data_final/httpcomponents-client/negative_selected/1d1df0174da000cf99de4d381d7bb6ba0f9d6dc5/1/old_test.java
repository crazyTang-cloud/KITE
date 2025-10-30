    public void testLargeResponseIsTooLarge() throws Exception {

        responseHasValidEntity();
        entityHasValidContentStream();
        inputStreamReturnsValidBytes(5);

        getReader();

        replayMocks();
        boolean tooLarge = impl.isResponseTooLarge();
        byte[] result = impl.getResponseBytes();
        verifyMocks();

        Assert.assertTrue(tooLarge);

        Assert.assertArrayEquals(new byte[] { 1, 1, 1, 1, 1 }, result);
    }