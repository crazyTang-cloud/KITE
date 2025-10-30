    public void failForNullStream() throws Exception {
        new Output.NoNulls(() -> null).stream();
    }