    public void close() {
        try {
            flush();
        } finally {
            try {
                underlying.close();
            } finally {
                cache.close(cacheName);
            }
        }
    }