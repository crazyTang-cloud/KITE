    void testSignWithEcdsa() {
        DubboCertManager.KeyPair keyPair = DubboCertManager.signWithEcdsa();
        Assertions.assertNotNull(keyPair);
        Assertions.assertNotNull(keyPair.getPrivateKey());
        Assertions.assertNotNull(keyPair.getPublicKey());
        Assertions.assertNotNull(keyPair.getSigner());
    }