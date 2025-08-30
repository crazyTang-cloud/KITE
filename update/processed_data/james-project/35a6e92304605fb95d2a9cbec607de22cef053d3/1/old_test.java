    public void fromSetShouldReturnKeywordsFromSetOfKeywords() throws Exception {
        Keywords keywords = Keywords.factory()
            .fromSet(ImmutableSet.of(Keyword.ANSWERED));

        assertThat(keywords.getKeywords())
            .containsOnly(Keyword.ANSWERED);
    }