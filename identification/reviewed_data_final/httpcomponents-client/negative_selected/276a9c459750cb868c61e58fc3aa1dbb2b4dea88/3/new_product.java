    String getType1Message(final String host, final String domain) throws NTLMEngineException {
        return new Type1Message(domain, host).getResponse();
    }