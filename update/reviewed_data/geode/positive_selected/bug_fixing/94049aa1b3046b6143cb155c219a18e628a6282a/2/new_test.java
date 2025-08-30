  public void createRequestReturnsPrepareBackupRequest() throws Exception {
    assertThat(prepareBackupFactory.createRequest(sender, recipients, 1, targetDir, null))
        .isInstanceOf(PrepareBackupRequest.class);
  }