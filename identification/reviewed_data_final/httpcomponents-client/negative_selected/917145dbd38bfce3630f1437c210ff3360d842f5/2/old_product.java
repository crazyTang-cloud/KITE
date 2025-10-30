        public byte[] getNTLM2SessionResponse()
            throws NTLMEngineException {
            if (ntlm2SessionResponse == null)
                ntlm2SessionResponse = ntlm2SessionResponse(getNTLMHash(),challenge,getClientChallenge());
            return ntlm2SessionResponse;
        }