    public void testResponseDelayIsDifferenceBetweenResponseAndRequestTimes() {
        Date now = new Date();
        Date sixSecondsAgo = new Date(now.getTime() - 6 * 1000L);
        Date tenSecondsAgo = new Date(now.getTime() - 10 * 1000L);

        Header[] headers = new Header[]{};

        CacheEntry entry = new CacheEntry(tenSecondsAgo, sixSecondsAgo,
                new ProtocolVersion("HTTP",1,1), headers, new ByteArrayEntity(new byte[] {}),
                200, "OK");


        Assert.assertEquals(4, entry.getResponseDelaySecs());
    }