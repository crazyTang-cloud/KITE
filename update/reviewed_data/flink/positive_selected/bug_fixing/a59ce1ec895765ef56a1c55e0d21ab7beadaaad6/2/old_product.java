	public static SSLEngineFactory createRestClientSSLEngineFactory(final Configuration config) throws Exception {
		SSLContext sslContext = createRestClientSSLContext(config);
		if (sslContext == null) {
			throw new IllegalConfigurationException("SSL is not enabled for REST endpoints.");
		}

		return new SSLEngineFactory(
				sslContext,
				getEnabledProtocols(config),
				getEnabledCipherSuites(config),
				true,
				isRestSSLAuthenticationEnabled(config));
	}