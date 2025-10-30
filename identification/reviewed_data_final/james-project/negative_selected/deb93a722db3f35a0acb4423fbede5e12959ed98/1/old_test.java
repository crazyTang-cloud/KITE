    public void provideIndexNameShouldRetrievedConfiguredIndexName() throws ConfigurationException {
        PropertiesConfiguration configuration = new PropertiesConfiguration();
        String name = "name";
        configuration.addProperty("elasticsearch.index.name", name);

        ElasticSearchMailboxModule testee = new ElasticSearchMailboxModule();

        IndexName indexName = testee.provideIndexName(() -> configuration);

        assertThat(indexName)
            .isEqualTo(new IndexName(name));
    }