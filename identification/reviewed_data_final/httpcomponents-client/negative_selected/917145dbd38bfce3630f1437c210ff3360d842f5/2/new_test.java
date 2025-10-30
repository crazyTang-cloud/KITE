    public void testNTLM2SessionResponse() throws Exception {
        NTLMEngineImpl.CipherGen gen = new NTLMEngineImpl.CipherGen(
            "DOMAIN",
            "user",
            "SecREt01",
            toBytes("0123456789abcdef"),
            toBytes("02000c0044004f004d00410049004e0001000c005300450052005600450052000400140064006f006d00610069006e002e0063006f006d00030022007300650072007600650072002e0064006f006d00610069006e002e0063006f006d0000000000"),
            toBytes("ffffff0011223344"),
            null,
            toBytes("0090d336b734c301"));

        checkArraysMatch(toBytes("10d550832d12b2ccb79d5ad1f4eed3df82aca4c3681dd455"),
            gen.getNTLM2SessionResponse());
    }