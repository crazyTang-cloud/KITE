    public void close() {
        flush();
        underlying.close();
        cache.close(cacheName);
    }