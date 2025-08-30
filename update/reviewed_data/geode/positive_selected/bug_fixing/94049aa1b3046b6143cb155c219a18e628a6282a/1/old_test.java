  public void createPrepareBackupReturnsPrepareBackup() throws Exception {
    assertThat(prepareBackupFactory.createPrepareBackup(member, cache))
        .isInstanceOf(PrepareBackup.class);
  }