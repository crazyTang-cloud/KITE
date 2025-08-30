    public MigrationResult run() {
        return messageDAOV1.readAll()
            .map(this::migrate)
            .reduce(MigrationResult.COMPLETED, Migration::combine);
    }