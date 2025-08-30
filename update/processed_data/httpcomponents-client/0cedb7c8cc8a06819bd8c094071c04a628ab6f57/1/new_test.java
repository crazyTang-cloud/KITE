    public void testIsArbitraryMethodServableFromCache() {
        BasicHttpRequest request = new BasicHttpRequest("TRACE", "someUri");

        Assert.assertFalse(policy.isServableFromCache(request));

        request = new BasicHttpRequest("get", "someUri");

        Assert.assertFalse(policy.isServableFromCache(request));

    }