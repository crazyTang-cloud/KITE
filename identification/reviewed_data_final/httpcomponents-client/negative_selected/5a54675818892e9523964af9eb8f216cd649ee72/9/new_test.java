    public void testCorrectedReceivedAgeIsAgeHeaderIfLarger() {
        Header[] headers = new Header[] { new BasicHeader("Age", "10"), };
        CacheEntry entry = new CacheEntry(new Date(), new Date(), HTTP_1_1,
                headers, new ByteArrayEntity(new byte[] {}), 200, "OK") {

            private static final long serialVersionUID = 1L;

            @Override
            protected long getApparentAgeSecs() {
                return 6;
            }
        };


        Assert.assertEquals(10, entry.getCorrectedReceivedAgeSecs());
    }