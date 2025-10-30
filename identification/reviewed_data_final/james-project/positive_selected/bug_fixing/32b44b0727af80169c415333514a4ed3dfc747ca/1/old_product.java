    public ProtocolResponse handle(AuthenticatedProtocolRequest request) {
        Builder responseBuilder = JmapResponse.builder().clientId(request.getClientId());
        return Optional.ofNullable(methods.get(request.getMethodName()))
                        .map(extractAndProcess(request, responseBuilder))
                        .map(jmapResponseWriter::formatMethodResponse)
                        .orElseThrow(() -> new IllegalStateException("unknown method"));
    }