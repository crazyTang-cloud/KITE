    public void testHashCode() {
        new Assertion<>(
            "hashCode() must be equal to hashCode of the corresponding List",
            new Immutable<>(1, 2, 3).hashCode(),
            new IsEqual<>(
                new Immutable<>(1, 2, 3).hashCode()
            )
        ).affirm();
    }