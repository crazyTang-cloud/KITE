    public int pendingRequestCount() {
        synchronized (this) {
            return unsent.requestCount() + client.inFlightRequestCount();
        }
    }