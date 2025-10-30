    public static <O> FailableStream<O> stream(final Collection<O> pStream) {
        return stream(pStream.stream());
    }