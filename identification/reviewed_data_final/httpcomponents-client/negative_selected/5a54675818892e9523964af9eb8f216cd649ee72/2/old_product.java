    protected long getResponseDelaySecs() {
        long diff = responseDate.getTime() - requestDate.getTime();
        return (diff / 1000L);
    }