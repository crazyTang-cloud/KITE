    public void upgradeToVersionShouldThrowWhenCurrentVersionIsUpToDate() throws Exception {
        expectedException.expect(IllegalStateException.class);

        when(schemaVersionDAO.getCurrentSchemaVersion()).thenReturn(CompletableFuture.completedFuture(Optional.of(CURRENT_VERSION)));

        testee.upgradeToVersion(OLDER_VERSION);
    }