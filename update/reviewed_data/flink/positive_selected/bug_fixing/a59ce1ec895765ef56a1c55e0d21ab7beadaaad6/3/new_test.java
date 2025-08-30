	public void testRESTServerSSL() throws Exception {
		Configuration serverConfig = createRestSslConfigWithKeyStore();

		SSLHandlerFactory ssl = SSLUtils.createRestServerSSLEngineFactory(serverConfig);
		assertNotNull(ssl);
	}