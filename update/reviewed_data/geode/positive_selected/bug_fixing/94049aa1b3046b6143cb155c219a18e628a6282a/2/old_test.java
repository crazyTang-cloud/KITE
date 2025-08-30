  public void createRequestReturnsPrepareBackupRequest() throws Exception {
    assertThat(prepareBackupFactory.createRequest(sender, recipients, 1))
        .isInstanceOf(PrepareBackupRequest.class);
  }