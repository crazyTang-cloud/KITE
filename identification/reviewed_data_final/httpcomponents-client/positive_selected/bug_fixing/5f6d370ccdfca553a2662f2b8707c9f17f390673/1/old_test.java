    public void testSuitableForGETIfHeadResponseCachingEnabledAndEntryDoesNotSpecifyARequestMethodButContains204Response() {
        impl = new CachedResponseSuitabilityChecker(CacheConfig.custom().build());
        final Header[] headers = {
                new BasicHeader("Date", DateUtils.formatStandardDate(tenSecondsAgo)),
                new BasicHeader("Cache-Control", "max-age=3600")
        };
        entry = HttpTestUtils.make204CacheEntryWithNoRequestMethod(headers);

        Assertions.assertTrue(impl.canCachedResponseBeUsed(host, request, entry, now));
    }