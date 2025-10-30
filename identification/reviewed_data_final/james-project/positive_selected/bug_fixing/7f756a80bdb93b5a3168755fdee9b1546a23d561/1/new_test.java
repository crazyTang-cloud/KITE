    public void deleteMessage() throws Exception {
        String messageId = "1:2";
        String content = "{\"message\": \"trying out Elasticsearch\"}";

        testee.index(messageId, content);
        elasticSearch.awaitForElasticSearch();

        testee.delete(ImmutableList.of(messageId));
        elasticSearch.awaitForElasticSearch();
        
        try (RestHighLevelClient client = getESClient()) {
            SearchResponse searchResponse = client.search(
                new SearchRequest(INDEX_NAME.getValue())
                    .types(TYPE_NAME.getValue())
                    .source(new SearchSourceBuilder().query(QueryBuilders.matchAllQuery())),
                RequestOptions.DEFAULT);
            assertThat(searchResponse.getHits().getTotalHits()).isEqualTo(0);
        }
    }