    public void deleteMessage() {
        String messageId = "1:2";
        String content = "{\"message\": \"trying out Elasticsearch\"}";

        testee.index(messageId, content);
        elasticSearch.awaitForElasticSearch();

        testee.delete(ImmutableList.of(messageId));
        elasticSearch.awaitForElasticSearch();
        
        try (Client client = getESClient()) {
            SearchResponse searchResponse = client.prepareSearch(INDEX_NAME.getValue())
                    .setTypes(TYPE_NAME.getValue())
                    .setQuery(QueryBuilders.matchAllQuery())
                    .get();
            assertThat(searchResponse.getHits().getTotalHits()).isEqualTo(0);
        }
    }