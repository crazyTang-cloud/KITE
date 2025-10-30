    public Result run() {
        try {
            return attachmentDAOV1.retrieveAll()
                .map(this::migrateAttachment)
                .reduce(Result.COMPLETED, Task::combine);
        } catch (Exception e) {
            LOGGER.error("Error while performing attachmentDAO V2 migration", e);
            return Result.PARTIAL;
        }
    }