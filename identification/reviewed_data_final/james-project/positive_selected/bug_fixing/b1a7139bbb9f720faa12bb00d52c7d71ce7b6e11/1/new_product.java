    public Migration upgradeToVersion(int newVersion) {
        int currentVersion = getCurrentVersion().orElse(DEFAULT_VERSION);
        assertMigrationNeeded(newVersion, currentVersion);

        Migration migrationCombination = IntStream.range(currentVersion, newVersion)
            .boxed()
            .map(this::validateVersionNumber)
            .map(this::toMigration)
            .reduce(Migration.IDENTITY, Migration::combine);
        return new MigrationTask(migrationCombination, newVersion);
    }