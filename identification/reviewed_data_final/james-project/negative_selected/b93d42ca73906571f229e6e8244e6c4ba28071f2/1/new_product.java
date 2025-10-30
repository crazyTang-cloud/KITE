    public CompletableFuture<Void> activate(String username, String scriptName) {
        return cassandraAsyncExecutor.executeVoid(
            insertActive.bind()
                .setString(USER_NAME, username)
                .setString(SCRIPT_NAME, scriptName)
                .setTimestamp(DATE, new Date()));
    }