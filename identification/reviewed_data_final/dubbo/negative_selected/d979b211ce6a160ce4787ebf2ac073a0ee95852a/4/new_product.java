    public void unsubscribe(URL url, NotifyListener listener) {
        this.unsubscribe(
                new com.alibaba.dubbo.common.DelegateURL(url),
                new com.alibaba.dubbo.registry.NotifyListener.CompatibleNotifyListener(listener));
    }