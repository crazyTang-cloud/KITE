    void updateShouldBeIdempotent() throws Exception {
        testee.add(session, mailbox, MESSAGE_1).block();
        elasticSearch.awaitForElasticSearch();

        Flags newFlags = new Flags(Flags.Flag.ANSWERED);
        UpdatedFlags updatedFlags = UpdatedFlags.builder()
            .uid(MESSAGE_UID_1)
            .modSeq(MOD_SEQ)
            .oldFlags(new Flags())
            .newFlags(newFlags)
            .build();

        testee.update(session, mailbox, Lists.newArrayList(updatedFlags)).block();
        testee.update(session, mailbox, Lists.newArrayList(updatedFlags)).block();
        elasticSearch.awaitForElasticSearch();

        SearchQuery query = new SearchQuery(SearchQuery.flagIsSet(Flags.Flag.ANSWERED));
        assertThat(testee.search(session, mailbox, query))
            .containsExactly(MESSAGE_1.getUid());
    }