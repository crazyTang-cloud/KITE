  public void returnsCorrectWriterType() {
    Properties properties = new Properties();
    properties.setProperty(TYPE, FILE_SYSTEM.getType());
    properties.setProperty(TIMESTAMP, "yyyy-MM-dd-HH-mm-ss");
    properties.setProperty(TARGET_DIR, "targetDir");
    properties.setProperty(BASELINE_DIR, "baselineDir");

    assertThat(FILE_SYSTEM.createWriter(properties, "memberId"))
        .isInstanceOf(FileSystemBackupWriter.class);
  }