    public void subscribe(String service, Map<String, String> parameters, NotifyListener listener) {
        super.subscribe(service, parameters, listener);
        send("subscribe " + service + " " + StringUtils.toQueryString(parameters));
        synchronized (this) {
            try {
                this.wait(5000);
            } catch (InterruptedException e) {
            }
        }
    }