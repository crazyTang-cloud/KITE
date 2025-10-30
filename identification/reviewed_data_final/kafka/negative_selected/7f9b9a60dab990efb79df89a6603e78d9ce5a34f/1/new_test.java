    public void testReconfiguration() throws Exception {
        File trustStoreFile = File.createTempFile("truststore", ".jks");
        Map<String, Object> sslConfig = TestSslUtils.createSslConfig(false, true, Mode.SERVER, trustStoreFile, "server");
        SslFactory sslFactory = new SslFactory(Mode.SERVER);
        sslFactory.configure(sslConfig);
        SSLContext sslContext = sslFactory.sslContext();
        assertNotNull("SSL context not created", sslContext);
        assertSame("SSL context recreated unnecessarily", sslContext, sslFactory.sslContext());
        assertFalse(sslFactory.createSslEngine("localhost", 0).getUseClientMode());

        // Verify that context is not recreated on reconfigure() if config and file are not changed
        sslFactory.reconfigure(sslConfig);
        assertSame("SSL context recreated unnecessarily", sslContext, sslFactory.sslContext());

        // Verify that context is recreated on reconfigure() if config is changed
        trustStoreFile = File.createTempFile("truststore", ".jks");
        sslConfig = TestSslUtils.createSslConfig(false, true, Mode.SERVER, trustStoreFile, "server");
        sslFactory.reconfigure(sslConfig);
        assertNotSame("SSL context not recreated", sslContext, sslFactory.sslContext());
        sslContext = sslFactory.sslContext();

        // Verify that context is recreated on reconfigure() if config is not changed, but truststore file was modified
        trustStoreFile.setLastModified(System.currentTimeMillis() + 10000);
        sslFactory.reconfigure(sslConfig);
        assertNotSame("SSL context not recreated", sslContext, sslFactory.sslContext());
        sslContext = sslFactory.sslContext();

        // Verify that context is recreated on reconfigure() if config is not changed, but keystore file was modified
        File keyStoreFile = new File((String) sslConfig.get(SslConfigs.SSL_KEYSTORE_LOCATION_CONFIG));
        keyStoreFile.setLastModified(System.currentTimeMillis() + 10000);
        sslFactory.reconfigure(sslConfig);
        assertNotSame("SSL context not recreated", sslContext, sslFactory.sslContext());
        sslContext = sslFactory.sslContext();

        // Verify that context is recreated after validation on reconfigure() if config is not changed, but keystore file was modified
        keyStoreFile.setLastModified(System.currentTimeMillis() + 15000);
        sslFactory.validateReconfiguration(sslConfig);
        sslFactory.reconfigure(sslConfig);
        assertNotSame("SSL context not recreated", sslContext, sslFactory.sslContext());
        sslContext = sslFactory.sslContext();

        // Verify that the context is not recreated if modification time cannot be determined
        keyStoreFile.setLastModified(System.currentTimeMillis() + 20000);
        Files.delete(keyStoreFile.toPath());
        sslFactory.reconfigure(sslConfig);
        assertSame("SSL context recreated unnecessarily", sslContext, sslFactory.sslContext());
    }