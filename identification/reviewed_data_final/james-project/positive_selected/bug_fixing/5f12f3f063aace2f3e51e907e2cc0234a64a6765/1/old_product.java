    public ProtocolResponse formatMethodResponse(ProtocolRequest request, JmapResponse jmapResponse) {
        ObjectNode objectNode = objectMapper.valueToTree(jmapResponse);
        return new ProtocolResponse(request.getMethod(), objectNode, request.getClientId());
    }