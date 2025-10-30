    public void emptyIterator() throws Exception {
        MatcherAssert.assertThat(
            new Or(
                new ArrayAsIterable<Scalar<Boolean>>()
            ).asValue(),
            Matchers.equalTo(false)
        );
    }