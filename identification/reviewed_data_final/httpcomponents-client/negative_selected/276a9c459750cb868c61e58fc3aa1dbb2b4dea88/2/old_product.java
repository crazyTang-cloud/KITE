    String getType3Message(String user, String password, String host, String domain,
            byte[] nonce, int type2Flags, String target, byte[] targetInformation)
            throws NTLMEngineException {
        return new Type3Message(domain, host, user, password, nonce, type2Flags, target,
                targetInformation).getResponse();
    }