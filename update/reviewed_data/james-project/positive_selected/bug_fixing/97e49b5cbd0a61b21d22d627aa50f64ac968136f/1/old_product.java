    public ProtocolResponse handle(ProtocolRequest request) {
        return Optional.ofNullable(methods.get(request.getMethod()))
            .map(method -> method.process(request))
            .orElseThrow(() -> new IllegalStateException("unknown method"));
    }