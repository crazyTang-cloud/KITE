    public void subscribe(String service, URL url, NotifyListener listener) {
        super.subscribe(service, url, listener);
        send(SUBSCRIBE + " " + url.toFullString());
        synchronized (this) {
            try {
                this.wait(5000);
            } catch (InterruptedException e) {
            }
        }
    }