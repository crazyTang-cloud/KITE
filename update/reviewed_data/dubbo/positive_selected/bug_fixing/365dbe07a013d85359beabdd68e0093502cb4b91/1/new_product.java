    public void register(URL url, NotifyListener listener) {
        super.register(url, listener);
        registered(url);
    }