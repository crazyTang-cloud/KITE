	public void testRESTClientSSL() throws Exception {
		Configuration clientConfig = createRestSslConfigWithTrustStore();

		SSLEngineFactory ssl = SSLUtils.createRestClientSSLEngineFactory(clientConfig);
		assertNotNull(ssl);
	}