    public void determinesEmptyText() throws IOException {
        MatcherAssert.assertThat(
                new BlankText(
                        new StringAsText("")
                ).asValue(),
                Matchers.is(Boolean.TRUE)
        );
    }