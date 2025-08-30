    void deleteShouldRemoveIndex() throws IOException {
        testee.add(session, mailbox, MESSAGE_1).block();
        elasticSearch.awaitForElasticSearch();

        testee.delete(session, mailbox, Lists.newArrayList(MESSAGE_UID_1)).block();
        elasticSearch.awaitForElasticSearch();

        SearchQuery query = new SearchQuery(SearchQuery.all());
        assertThat(testee.search(session, mailbox, query))
            .isEmpty();
    }