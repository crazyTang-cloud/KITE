    public void runShouldSucceedWhenNoMessages() throws Exception {
        assertThat(testee.run()).isEqualTo(Migration.MigrationResult.COMPLETED);
    }