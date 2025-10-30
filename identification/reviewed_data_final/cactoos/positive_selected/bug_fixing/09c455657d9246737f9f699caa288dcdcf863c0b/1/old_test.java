    public void testToString() {
        new Assertion<>(
            "toString() must be equals to original",
            new Immutable<>(
                new ListOf<>("a", "b", "c")
            ).toString(),
            new IsEqual<>(
                new ListOf<>("a", "b", "c").toString()
            )
        ).affirm();
    }