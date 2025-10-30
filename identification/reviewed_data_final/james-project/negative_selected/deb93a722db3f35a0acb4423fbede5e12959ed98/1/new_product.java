    protected IndexName provideIndexName(ElasticSearchConfiguration elasticSearchConfiguration)
            throws ConfigurationException {
        try {
            return Optional.ofNullable(elasticSearchConfiguration.getConfiguration()
                .getString("elasticsearch.index.name"))
                .map(IndexName::new)
                .orElse(MailboxElasticsearchConstants.DEFAULT_MAILBOX_INDEX);
        } catch (FileNotFoundException e) {
            LOGGER.info("Could not find ElasticSearch configuration file. Using default index {}", MailboxElasticsearchConstants.DEFAULT_MAILBOX_INDEX.getValue());
            return MailboxElasticsearchConstants.DEFAULT_MAILBOX_INDEX;
        }
    }