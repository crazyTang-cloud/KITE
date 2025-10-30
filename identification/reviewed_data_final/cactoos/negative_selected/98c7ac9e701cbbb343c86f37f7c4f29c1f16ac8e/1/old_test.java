    public void notEquals() throws Exception {
        new Assertion<>(
                "Must return false for non equal objects",
                () -> !new EqualsNullable(1, 2).value(),
                new IsTrue()
        ).affirm();
    }