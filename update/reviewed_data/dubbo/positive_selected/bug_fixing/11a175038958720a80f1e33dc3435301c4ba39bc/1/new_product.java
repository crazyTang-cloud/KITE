    public boolean publishConfig(String key, String group, String content) {
        String path = getPathKey(group, key);
        zkClient.create(path, content, false);
        return true;
    }