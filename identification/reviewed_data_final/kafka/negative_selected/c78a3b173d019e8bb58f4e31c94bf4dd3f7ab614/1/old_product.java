    public Map<String, Object> getRestoreConsumerConfigs(String clientId) throws ConfigException {
        Map<String, Object> consumerProps = getClientPropsWithPrefix(CONSUMER_PREFIX);

        // disable auto commit and throw exception if there is user overridden values,
        // this is necessary for streams commit semantics
        if (consumerProps.containsKey(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG)) {
            throw new ConfigException("Unexpected user-specified consumer config " + ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG
                    + ", as the streams client will always turn off auto committing.");
        }

        // generate consumer configs from original properties and overridden maps
        Map<String, Object> props = clientProps(ConsumerConfig.configNames(), consumerProps, CONSUMER_DEFAULT_OVERRIDES);

        // bootstrap.servers should be from StreamsConfig
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, this.originals().get(BOOTSTRAP_SERVERS_CONFIG));

        // no need to set group id for a restore consumer
        props.remove(ConsumerConfig.GROUP_ID_CONFIG);

        // add client id with stream client id prefix
        props.put(CommonClientConfigs.CLIENT_ID_CONFIG, clientId + "-restore-consumer");

        return props;
    }