            void getSSLConfigurationShouldAcceptCaseInsensitiveStrategy() throws Exception {
                PropertiesConfiguration configuration = new PropertiesConfiguration();
                configuration.addProperty("elasticsearch.hosts", "127.0.0.1");

                configuration.addProperty("elasticsearch.hostScheme.https.sslValidationStrategy", "DEfault");

                assertThat(ElasticSearchConfiguration.fromProperties(configuration)
                        .getSslTrustConfiguration())
                    .isEqualTo(SSLTrustConfiguration.defaultBehavior());
            }