    public void reconfigure(Map<String, ?> configs) throws KafkaException {
        SecurityStore newKeystore = maybeCreateNewKeystore(configs);
        SecurityStore newTruststore = maybeCreateNewTruststore(configs);
        if (newKeystore != null || newTruststore != null) {
            try {
                SecurityStore keystore = newKeystore != null ? newKeystore : this.keystore;
                SecurityStore truststore = newTruststore != null ? newTruststore : this.truststore;
                this.sslContext = createSSLContext(keystore, truststore);
                log.info("Created new SSL context with keystore {} truststore {}", keystore, truststore);
                this.keystore = keystore;
                this.truststore = truststore;
            } catch (Exception e) {
                log.debug("Reconfiguration of SSL keystore/truststore failed", e);
                throw new ConfigException("Reconfiguration of SSL keystore/truststore failed: " + e);
            }
        }
    }