    void deleteAllShouldRemoveAllIndexes() throws Exception {
        testee.add(session, mailbox, MESSAGE_1).block();
        testee.add(session, mailbox, MESSAGE_2).block();

        elasticSearch.awaitForElasticSearch();

        testee.deleteAll(session, mailbox.getMailboxId()).block();
        elasticSearch.awaitForElasticSearch();

        SearchQuery query = SearchQuery.of(SearchQuery.all());
        assertThat(testee.search(session, mailbox, query))
            .isEmpty();
    }