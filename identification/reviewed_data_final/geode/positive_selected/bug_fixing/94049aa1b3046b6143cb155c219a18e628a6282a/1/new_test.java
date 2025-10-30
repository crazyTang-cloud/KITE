  public void createPrepareBackupReturnsPrepareBackup() throws Exception {
    assertThat(prepareBackupFactory.createPrepareBackup(member, cache, targetDir, null))
        .isInstanceOf(PrepareBackup.class);
  }