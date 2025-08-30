    public void failForNullStream() throws IOException {
        new Output.NoNulls(() -> null).stream();
    }