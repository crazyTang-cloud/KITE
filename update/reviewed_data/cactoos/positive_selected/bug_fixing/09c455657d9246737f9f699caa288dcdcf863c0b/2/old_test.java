    public void testHashCode() {
        new Assertion<>(
            "hashCode() must be equals to original",
            new Immutable<>(
                new ListOf<>(1, 2, 3)
            ).hashCode(),
            new IsEqual<>(
                new ListOf<>(1, 2, 3).hashCode()
            )
        ).affirm();
    }