        public byte[] getNTLMResponse()
            throws NTLMEngineException {
            if (ntlmResponse == null)
                ntlmResponse = lmResponse(getNTLMHash(),challenge);
            return ntlmResponse;
        }