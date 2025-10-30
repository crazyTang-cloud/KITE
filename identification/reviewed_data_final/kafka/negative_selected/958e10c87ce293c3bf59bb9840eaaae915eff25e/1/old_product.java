    public static String storeChangelogTopic(String jobId, String storeName) {
        return jobId + "-" + storeName + STATE_CHANGELOG_TOPIC_SUFFIX;
    }