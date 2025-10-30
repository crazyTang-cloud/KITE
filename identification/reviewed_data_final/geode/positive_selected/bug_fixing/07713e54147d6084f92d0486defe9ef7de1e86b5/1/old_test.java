  public void hasCorrectProperties() {
    config = new ConnectionConfiguration(null, null, "username", "secret", parameters);

    assertThat(config.getConnectionProperties()).containsEntry("user", "username")
        .containsEntry("password", "secret").containsEntry("param1", "value1")
        .containsEntry("param2", "value2");
  }