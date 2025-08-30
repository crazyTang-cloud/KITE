  public void receiveMessage() throws Exception {
    InputStream inputStream = new ByteArrayInputStream(new byte[0]);
    OutputStream outputStream = new ByteArrayOutputStream(2);

    ProtobufStreamProcessor protobufStreamProcessor = new ProtobufStreamProcessor();
    InternalCache mockInternalCache = mock(InternalCache.class);
    protobufStreamProcessor.receiveMessage(inputStream, outputStream,
        new ExecutionContext(mockInternalCache));
  }