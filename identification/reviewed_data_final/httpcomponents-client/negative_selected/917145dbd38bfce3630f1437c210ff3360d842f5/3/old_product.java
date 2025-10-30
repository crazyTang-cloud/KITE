        public byte[] getNTLMv2Blob()
            throws NTLMEngineException {
            if (ntlmv2Blob == null)
                ntlmv2Blob = createBlob(getClientChallenge(), targetInformation, getTimestamp());
            return ntlmv2Blob;
        }