    public static Configuration jaasConfig(LoginType loginType, Map<String, ?> configs) {
        Password jaasConfigArgs = (Password) configs.get(SaslConfigs.SASL_JAAS_CONFIG);
        if (jaasConfigArgs != null) {
            if (loginType == LoginType.SERVER)
                throw new IllegalArgumentException("JAAS config property not supported for server");
            else
                return new JaasConfig(loginType, jaasConfigArgs.value());
        } else
            return defaultJaasConfig(loginType);
    }