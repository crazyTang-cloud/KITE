    public Stream<ProtocolResponse> handle(AuthenticatedProtocolRequest request) {
        return Optional.ofNullable(methods.get(request.getMethodName()))
                        .map(extractAndProcess(request))
                        .map(jmapResponseWriter::formatMethodResponse)
                        .orElseThrow(() -> new IllegalStateException("unknown method"));
    }