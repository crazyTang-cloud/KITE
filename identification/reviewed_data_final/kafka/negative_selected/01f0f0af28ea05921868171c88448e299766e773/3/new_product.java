    public void close() {
        try {
            flush();
        } finally {
            try {
                super.close();
            } finally {
                cache.close(cacheName);
            }
        }
    }