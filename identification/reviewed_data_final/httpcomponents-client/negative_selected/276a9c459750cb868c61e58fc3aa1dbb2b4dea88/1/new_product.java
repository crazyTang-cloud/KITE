    HttpHost getHttpHost(final HttpUriRequest request) {
        URI uri = request.getURI();
        return URIUtils.extractHost(uri);
    }