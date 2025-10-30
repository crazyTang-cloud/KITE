    public void testReconstructedSmallResponseHasCorrectLength() throws Exception {

        byte[] expectedArray = new byte[] { 1, 1, 1, 1 };

        InputStream stream = new ByteArrayInputStream(new byte[] {});

        responseReturnsHeaders();
        responseReturnsProtocolVersion();

        getReader();
        mockImplMethods("getResponseBytes", "getContentInputStream");
        getContentInputStreamReturns(stream);
        getResponseBytesReturns(expectedArray);
        replayMocks();

        HttpResponse response = impl.getReconstructedResponse();

        verifyMocks();

        Assert.assertNotNull("Response should not be null", response);
        InputStream resultStream = response.getEntity().getContent();

        byte[] buffer = new byte[expectedArray.length];
        resultStream.read(buffer);

        Assert.assertArrayEquals(expectedArray, buffer);
    }