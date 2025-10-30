    public ProtocolResponse formatMethodResponse(JmapResponse jmapResponse) {
        return new ProtocolResponse(
                jmapResponse.getMethod(), 
                objectMapper.valueToTree(jmapResponse.getResponse()), 
                jmapResponse.getClientId());
    }