    void addShouldBeIndempotent() throws Exception {
        testee.add(session, mailbox, MESSAGE_1);
        testee.add(session, mailbox, MESSAGE_1);

        elasticSearch.awaitForElasticSearch();

        SearchQuery query = new SearchQuery(SearchQuery.all());
        assertThat(testee.search(session, mailbox, query))
            .containsExactly(MESSAGE_1.getUid());
    }