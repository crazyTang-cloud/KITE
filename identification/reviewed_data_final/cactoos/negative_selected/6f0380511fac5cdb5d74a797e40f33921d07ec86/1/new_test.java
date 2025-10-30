    public void emptyIterator() throws Exception {
        MatcherAssert.assertThat(
            new Or(Collections.emptyList()).asValue(),
            Matchers.equalTo(false)
        );
    }