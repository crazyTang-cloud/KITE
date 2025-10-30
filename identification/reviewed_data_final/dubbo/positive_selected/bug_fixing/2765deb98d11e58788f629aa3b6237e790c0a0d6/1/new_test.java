    void headersToMap() {
        AbstractH2TransportListener listener = new AbstractH2TransportListener() {
            @Override
            public void onHeader(Http2Headers headers, boolean endStream) {

            }

            @Override
            public void onData(ByteBuf data, boolean endStream) {

            }

            @Override
            public void cancelByRemote(long errorCode) {

            }
        };
        DefaultHttp2Headers headers = new DefaultHttp2Headers();
        headers.scheme(HTTPS.name())
            .path("/foo.bar")
            .method(HttpMethod.POST.asciiName());
        headers.set("foo", "bar");
        final Map<String, Object> map = listener.headersToMap(headers, () -> null);
        Assertions.assertEquals(4, map.size());
    }