    public static ElasticSearchConfiguration fromProperties(PropertiesConfiguration configuration) throws ConfigurationException {
        int nbShards = configuration.getInt(ELASTICSEARCH_NB_SHARDS, DEFAULT_NB_SHARDS);
        int nbReplica = configuration.getInt(ELASTICSEARCH_NB_REPLICA, DEFAULT_NB_REPLICA);
        int maxRetries = configuration.getInt(ELASTICSEARCH_RETRY_CONNECTION_MAX_RETRIES, DEFAULT_CONNECTION_MAX_RETRIES);
        int minDelay = configuration.getInt(ELASTICSEARCH_RETRY_CONNECTION_MIN_DELAY, DEFAULT_CONNECTION_MIN_DELAY);
        IndexAttachments indexAttachments = provideIndexAttachments(configuration);
        ImmutableList<Host> hosts = getHosts(configuration);

        AliasName readAlias = Optional.ofNullable(configuration.getString(ELASTICSEARCH_ALIAS_READ_NAME))
            .map(AliasName::new)
            .orElse(MailboxElasticsearchConstants.DEFAULT_MAILBOX_READ_ALIAS);
        AliasName writeAlias = Optional.ofNullable(configuration.getString(ELASTICSEARCH_ALIAS_WRITE_NAME))
            .map(AliasName::new)
            .orElse(MailboxElasticsearchConstants.DEFAULT_MAILBOX_WRITE_ALIAS);
        IndexName indexName = Optional.ofNullable(configuration.getString(ELASTICSEARCH_INDEX_NAME))
            .map(IndexName::new)
            .orElse(MailboxElasticsearchConstants.DEFAULT_MAILBOX_INDEX);

        return new ElasticSearchConfiguration(
            hosts,
            indexName,
            readAlias,
            writeAlias,
            nbShards,
            nbReplica,
            minDelay,
            maxRetries,
            indexAttachments);
    }