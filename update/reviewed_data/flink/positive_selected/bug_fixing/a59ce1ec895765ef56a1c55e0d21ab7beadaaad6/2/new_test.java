	public void testRESTClientSSL() throws Exception {
		Configuration clientConfig = createRestSslConfigWithTrustStore();

		SSLHandlerFactory ssl = SSLUtils.createRestClientSSLEngineFactory(clientConfig);
		assertNotNull(ssl);
	}