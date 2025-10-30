    public boolean connectionFailed(Node node) {
        lock.lock();
        try {
            return client.connectionFailed(node);
        } finally {
            lock.unlock();
        }
    }