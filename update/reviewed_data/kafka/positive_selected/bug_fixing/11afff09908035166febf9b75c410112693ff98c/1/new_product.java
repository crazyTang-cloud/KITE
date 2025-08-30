    static Map<String, String> tags(String... keyValue) {
        if ((keyValue.length % 2) != 0)
            throw new IllegalArgumentException("keyValue needs to be specified in pairs");
        Map<String, String> tags = new LinkedHashMap<>();
        for (int i = 0; i < keyValue.length; i += 2) {
            tags.put(makeValidName(keyValue[i]), makeValidName(keyValue[i + 1]));
        }
        return tags;
    }