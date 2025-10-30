    static Map<String, String> tags(String workerId, String... keyValue) {
        if ((keyValue.length % 2) != 0)
            throw new IllegalArgumentException("keyValue needs to be specified in pairs");
        Map<String, String> tags = new LinkedHashMap<>();
        if (workerId != null && !workerId.trim().isEmpty()) {
            tags.put(WORKER_ID_TAG_NAME, makeValidName(workerId));
        }
        for (int i = 0; i < keyValue.length; i += 2) {
            tags.put(makeValidName(keyValue[i]), makeValidName(keyValue[i + 1]));
        }
        return tags;
    }