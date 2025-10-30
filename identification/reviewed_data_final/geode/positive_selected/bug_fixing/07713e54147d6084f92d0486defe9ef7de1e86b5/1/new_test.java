  public void hasCorrectProperties() {
    config = new ConnectionConfiguration(null, null, null, null, parameters);

    assertThat(config.getConnectionProperties()).containsEntry("param1", "value1")
        .containsEntry("param2", "value2");
  }