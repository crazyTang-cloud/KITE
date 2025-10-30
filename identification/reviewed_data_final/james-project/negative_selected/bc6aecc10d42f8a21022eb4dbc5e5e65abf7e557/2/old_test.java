    void addShouldIndexMessageWithoutAttachment() throws Exception {
        testee.add(session, mailbox, MESSAGE_1).block();
        elasticSearch.awaitForElasticSearch();

        SearchQuery query = SearchQuery.of(SearchQuery.all());
        assertThat(testee.search(session, mailbox, query))
            .containsExactly(MESSAGE_1.getUid());
    }