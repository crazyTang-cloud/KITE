    public int pendingRequestCount() {
        synchronized (this) {
            int total = 0;
            for (List<ClientRequest> requests: unsent.values())
                total += requests.size();
            return total + client.inFlightRequestCount();
        }
    }