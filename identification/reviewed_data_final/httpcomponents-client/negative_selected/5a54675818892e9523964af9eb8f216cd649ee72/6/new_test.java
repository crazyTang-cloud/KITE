    public void testCorrectedInitialAgeIsCorrectedReceivedAgePlusResponseDelay() {
        CacheEntry entry = new CacheEntry(new Date(), new Date(), HTTP_1_1, new Header[] {},
                new ByteArrayEntity(new byte[] {}), 200, "OK") {
            private static final long serialVersionUID = 1L;

            @Override
            protected long getCorrectedReceivedAgeSecs() {
                return 7;
            }

            @Override
            protected long getResponseDelaySecs() {
                return 13;
            }
        };
        Assert.assertEquals(20, entry.getCorrectedInitialAgeSecs());
    }