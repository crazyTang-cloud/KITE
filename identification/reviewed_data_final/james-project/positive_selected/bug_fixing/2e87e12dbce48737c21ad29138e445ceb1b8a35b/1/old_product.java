        static SSLTrustConfiguration defaultBehavior() {
            return new SSLTrustConfiguration(SSLValidationStrategy.DEFAULT, Optional.empty());
        }