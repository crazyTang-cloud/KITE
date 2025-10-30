    public void extractsHostNameFromUriRequest() {
        assertEquals(new HttpHost("www.example.com"),
                impl.getHttpHost(new HttpGet("http://www.example.com/")));
    }