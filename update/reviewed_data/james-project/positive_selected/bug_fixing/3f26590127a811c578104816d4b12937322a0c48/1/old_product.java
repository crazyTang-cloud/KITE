    public MigrationResult run() {
        try {
            return attachmentDAOV1.retrieveAll()
                .map(this::migrateAttachment)
                .reduce(MigrationResult.COMPLETED, Migration::combine);
        } catch (Exception e) {
            LOGGER.error("Error while performing attachmentDAO V2 migration", e);
            return MigrationResult.PARTIAL;
        }
    }