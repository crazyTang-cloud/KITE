    public void flushInvalidatedCacheEntries(HttpHost host, HttpRequest req) throws IOException {
        if (requestShouldNotBeCached(req)) {
            log.debug("Request should not be cached");

            String theUri = uriExtractor.getURI(host, req);

            HttpCacheEntry parent = storage.getEntry(theUri);

            log.debug("parent entry: " + parent);

            if (parent != null) {
                for (String variantURI : parent.getVariantMap().values()) {
                    storage.removeEntry(variantURI);
                }
                storage.removeEntry(theUri);
            }
            URL reqURL;
            try {
                reqURL = new URL(theUri);
            } catch (MalformedURLException mue) {
                log.error("Couldn't transform request into valid URL");
                return;
            }
            Header clHdr = req.getFirstHeader("Content-Location");
            if (clHdr != null) {
                String contentLocation = clHdr.getValue();
                if (!flushAbsoluteUriFromSameHost(reqURL, contentLocation)) {
                    flushRelativeUriFromSameHost(reqURL, contentLocation);
                }
            }
            Header lHdr = req.getFirstHeader("Location");
            if (lHdr != null) {
                flushAbsoluteUriFromSameHost(reqURL, lHdr.getValue());
            }
        }
    }