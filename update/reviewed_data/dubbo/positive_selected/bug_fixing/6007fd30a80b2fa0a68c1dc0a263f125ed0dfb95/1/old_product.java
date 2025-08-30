    public static List<URL> parseConfigurators(String rawConfig, String serviceKey) {
        List<URL> urls = new ArrayList<>();
        ConfiguratorConfig configuratorConfig = parseObject(rawConfig, ConfiguratorConfig.class);

        String scope = configuratorConfig.getScope();
        List<ConfigItem> items = configuratorConfig.getConfigs();

        if (ConfiguratorConfig.SCOPE_APPLICATION.equals(scope)) {
            items.forEach(item -> urls.addAll(
                    appItemToUrls(item, configuratorConfig.getKey(), serviceKey)
                            .stream()
                            .map(u -> u.addParameter(Constants.CATEGORY_KEY, Constants.APP_DYNAMIC_CONFIGURATORS_CATEGORY))
                            .map(u -> u.addParameter(Constants.ENABLED_KEY, configuratorConfig.isEnabled()))
                            .map(u -> u.addParameter(Constants.API_VERSION_KEY, configuratorConfig.getApiVersion()))
                            .collect(Collectors.toList())
            ));
        } else { // servcie scope by default.
            items.forEach(item -> urls.addAll(
                    serviceItemToUrls(item, configuratorConfig.getKey())
                            .stream()
                            .map(u -> u.addParameter(Constants.ENABLED_KEY, configuratorConfig.isEnabled()))
                            .map(u -> u.addParameter(Constants.API_VERSION_KEY, configuratorConfig.getApiVersion()))
                            .collect(Collectors.toList()))
            );
        }
        return urls;
    }