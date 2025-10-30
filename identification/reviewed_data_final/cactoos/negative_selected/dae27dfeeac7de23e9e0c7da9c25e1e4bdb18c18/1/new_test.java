    public void generatesRandomTextOfRandomLength() throws Exception {
        MatcherAssert.assertThat(
            "Generated text is empty",
            new RandomText().asString().length(),
            Matchers.greaterThan(0)
        );
    }