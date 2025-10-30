    public long availableMemory() {
        lock.lock();
        try {
            return this.availableMemory + freeSize() * (long) this.poolableSize;
        } finally {
            lock.unlock();
        }
    }