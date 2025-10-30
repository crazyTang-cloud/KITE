    public Map<String, Object> getProducerConfigs(String clientId) {
        // generate producer configs from original properties and overridden maps
        final Map<String, Object> props = new HashMap<>(PRODUCER_DEFAULT_OVERRIDES);
        props.putAll(getClientPropsWithPrefix(PRODUCER_PREFIX, ProducerConfig.configNames()));

        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, this.originals().get(BOOTSTRAP_SERVERS_CONFIG));
        // add client id with stream client id prefix
        props.put(CommonClientConfigs.CLIENT_ID_CONFIG, clientId + "-producer");

        return props;
    }