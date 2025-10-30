    public void testNTLMResponse() throws Exception {
        NTLMEngineImpl.CipherGen gen = new NTLMEngineImpl.CipherGen(
            null,
            null,
            "SecREt01",
            toBytes("0123456789abcdef"),
            null,
            null,
            null,
            null);

        checkArraysMatch(toBytes("25a98c1c31e81847466b29b2df4680f39958fb8c213a9cc6"),
            gen.getNTLMResponse());
    }