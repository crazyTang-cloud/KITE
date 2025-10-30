    public void testGenericCookieFormatting() throws Exception {
        final Header header = new BasicHeader("Set-Cookie",
            "name=value; path=/; domain=.mydomain.com");
        final CookieSpec cookiespec = new BrowserCompatSpec();
        final CookieOrigin origin = new CookieOrigin("myhost.mydomain.com", 80, "/", false);
        final List<Cookie> cookies = cookiespec.parse(header, origin);
        cookiespec.validate(cookies.get(0), origin);
        final List<Header> headers = cookiespec.formatCookies(cookies);
        Assert.assertNotNull(headers);
        Assert.assertEquals(1, headers.size());
        Assert.assertEquals("name=value", headers.get(0).getValue());
    }