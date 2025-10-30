    public Object getInternalProperty(String key) {
        String value = getenv(key);
        if (StringUtils.isEmpty(value)) {
            value = getenv(StringUtils.toOSStyleKey(key));
        }
        return value;
    }