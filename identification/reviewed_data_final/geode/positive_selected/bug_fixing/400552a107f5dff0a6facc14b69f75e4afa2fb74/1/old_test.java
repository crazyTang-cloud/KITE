  public void testAcceptFileWithCreateTimeAvailable() throws Exception {
    long now = System.currentTimeMillis();
    Path path = mock(Path.class);
    when(path.toFile()).thenReturn(mock(File.class));
    when(path.toFile().lastModified()).thenReturn(System.currentTimeMillis());
    BasicFileAttributes attributes = mock(BasicFileAttributes.class);
    when(path.getFileSystem()).thenReturn(mock(FileSystem.class));
    when(path.getFileSystem().provider()).thenReturn(mock(FileSystemProvider.class));
    when(path.getFileSystem().provider().readAttributes(path, BasicFileAttributes.class))
        .thenReturn(attributes);
    when(attributes.creationTime()).thenReturn(FileTime.fromMillis(now - 10000));

    // a filter with no start/end date should accept this file
    LogFilter filter = new LogFilter(Level.INFO, null, null);
    assertThat(filter.acceptsFile(path)).isTrue();

    // a filter with a start date of now should not accept the file
    filter = new LogFilter(Level.INFO, LocalDateTime.now(), null);
    assertThat(filter.acceptsFile(path)).isFalse();

    // a filter with a start date of now minus an hour should not accept the file
    filter = new LogFilter(Level.INFO, LocalDateTime.now().minusHours(1), null);
    assertThat(filter.acceptsFile(path)).isTrue();

    // a filter with an end date of now should accept the file
    filter = new LogFilter(Level.INFO, null, LocalDateTime.now());
    assertThat(filter.acceptsFile(path)).isTrue();

    // a filter with an end date of an hour ago should not accept the file
    filter = new LogFilter(Level.INFO, null, LocalDateTime.now().minusHours(1));
    assertThat(filter.acceptsFile(path)).isFalse();
  }