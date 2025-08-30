    public synchronized void addListenerAndNotify(String serviceKey, NotifyListener listener) {
        if (destroyed.get()) {
            return;
        }

        Set<NotifyListenerWithKey> notifyListeners = this.listeners.computeIfAbsent(serviceKey, _k -> new ConcurrentHashSet<>());
        // {@code protocolServiceKeysToConsume} will be specific protocols configured in reference config or default protocols supported by framework.
        Set<String> protocolServiceKeysToConsume = getProtocolServiceKeyList(serviceKey, listener);
        // Add current listener to serviceKey set, there will have more than one listener when multiple references of one same service is configured.
        NotifyListenerWithKey listenerWithKey = new NotifyListenerWithKey(serviceKey, protocolServiceKeysToConsume, listener);
        notifyListeners.add(listenerWithKey);

        // Aggregate address and notify on subscription.
        List<URL> urls;
        if (protocolServiceKeysToConsume.size() > 1) {
            urls = new ArrayList<>();
            for (String protocolServiceKey : protocolServiceKeysToConsume) {
                List<URL> urlsOfProtocol = getAddresses(protocolServiceKey, listener.getConsumerUrl());
                if (CollectionUtils.isNotEmpty(urlsOfProtocol)) {
                    logger.info(String.format("Found %s urls of protocol service key %s ", urlsOfProtocol.size(), protocolServiceKey));
                    urls.addAll(urlsOfProtocol);
                }
            }
        } else {
            urls = getAddresses(protocolServiceKeysToConsume.iterator().next(), listener.getConsumerUrl());
        }

        if (CollectionUtils.isNotEmpty(urls)) {
            logger.info(String.format("Notify serviceKey: %s, listener: %s with %s urls on subscription", serviceKey, listener, urls.size()));
            listener.notify(urls);
        }
    }