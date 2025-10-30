    public void subscribe(URL url, NotifyListener listener) {
        this.subscribe(
                new com.alibaba.dubbo.common.DelegateURL(url),
                new com.alibaba.dubbo.registry.NotifyListener.CompatibleNotifyListener(listener));
    }