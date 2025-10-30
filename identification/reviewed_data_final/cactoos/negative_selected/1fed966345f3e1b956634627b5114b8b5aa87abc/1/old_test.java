    public void failsForEmptyIterable() throws Exception {
        new Reduced<>(
            (first, last) -> first,
            Collections.emptyList()
        ).value();
    }