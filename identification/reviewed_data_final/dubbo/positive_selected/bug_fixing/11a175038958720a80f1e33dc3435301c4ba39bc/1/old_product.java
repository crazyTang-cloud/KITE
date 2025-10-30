    public boolean publishConfig(String key, String group, String content) {
        String path = getPathKey(group, key);
        zkClient.create(path + PATH_SEPARATOR + content, false);
        return true;
    }