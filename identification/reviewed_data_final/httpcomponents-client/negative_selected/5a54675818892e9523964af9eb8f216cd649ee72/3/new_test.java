    public void testResidentTimeSecondsIsTimeSinceResponseTime() {
        final Date now = new Date();
        Date sixSecondsAgo = new Date(now.getTime() - 6 * 1000L);

        CacheEntry entry = new CacheEntry(new Date(), sixSecondsAgo, HTTP_1_1, new Header[]{},
                new ByteArrayEntity(new byte[] {}), 200, "OK") {
            private static final long serialVersionUID = 1L;

            @Override
            protected Date getCurrentDate() {
                return now;
            }
        };

        Assert.assertEquals(6, entry.getResidentTimeSecs());
    }