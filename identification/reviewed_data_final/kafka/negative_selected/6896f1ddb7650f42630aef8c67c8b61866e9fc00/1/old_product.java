    public void wakeup() {
        // wakeup should be safe without holding the client lock since it simply delegates to
        // Selector's wakeup, which is threadsafe
        log.trace("Received user wakeup");
        this.wakeup.set(true);
        this.client.wakeup();
    }