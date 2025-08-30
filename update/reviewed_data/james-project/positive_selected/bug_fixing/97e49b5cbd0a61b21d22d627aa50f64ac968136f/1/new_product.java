    public ProtocolResponse handle(AuthenticatedProtocolRequest request) {
        return Optional.ofNullable(methods.get(request.getMethod()))
            .map(method -> method.process(request))
            .orElseThrow(() -> new IllegalStateException("unknown method"));
    }