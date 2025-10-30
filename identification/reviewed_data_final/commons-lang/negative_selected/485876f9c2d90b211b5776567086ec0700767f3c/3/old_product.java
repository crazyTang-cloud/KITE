    public static <O> FailableStream<O> stream(Collection<O> pStream) {
        return stream(pStream.stream());
    }