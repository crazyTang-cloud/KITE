    public void testParseWithQuotes() throws Exception {
        Header header = new BasicHeader("Set-Cookie"," cookie-name  =  \" cookie-value \" ;path=/");

        CookieSpec cookiespec = new BrowserCompatSpec();
        CookieOrigin origin = new CookieOrigin("127.0.0.1",80, "/", false);
        List<Cookie> cookies = cookiespec.parse(header, origin);
        for (int i = 0; i < cookies.size(); i++) {
            cookiespec.validate(cookies.get(i), origin);
        }
        assertEquals("Found 1 cookie.",1,cookies.size());
        assertEquals("Name","cookie-name",cookies.get(0).getName());
        assertEquals("Value"," cookie-value ",cookies.get(0).getValue());
        assertEquals("Domain","127.0.0.1",cookies.get(0).getDomain());
        assertEquals("Path","/",cookies.get(0).getPath());
        assertTrue("Secure",!cookies.get(0).isSecure());
        assertTrue("ExpiryDate",null == cookies.get(0).getExpiryDate());
        assertTrue("Comment",null == cookies.get(0).getComment());
    }