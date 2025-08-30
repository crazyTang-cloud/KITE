    public void testToString() {
        new Assertion<>(
            "toString() must be concatenation of nested elements",
            new Immutable<>("a", "b", "c").toString(),
            new IsEqual<>(
                "a, b, c"
            )
        ).affirm();
    }