	public void testRESTServerSSL() throws Exception {
		Configuration serverConfig = createRestSslConfigWithKeyStore();

		SSLEngineFactory ssl = SSLUtils.createRestServerSSLEngineFactory(serverConfig);
		assertNotNull(ssl);
	}