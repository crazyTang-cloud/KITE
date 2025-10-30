    public void testLargeResponseIsTooLarge() throws Exception {
        final byte[] buf = new byte[] { 1, 2, 3, 4, 5 };
        final CloseableHttpResponse response = make200Response(buf);

        impl = new SizeLimitedResponseReader(new HeapResourceFactory(), MAX_SIZE, request, response);

        impl.readResponse();
        final boolean tooLarge = impl.isLimitReached();
        final HttpResponse result = impl.getReconstructedResponse();
        final byte[] body = EntityUtils.toByteArray(result.getEntity());

        Assert.assertTrue(tooLarge);
        Assert.assertArrayEquals(buf, body);
    }