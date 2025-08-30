  public void receiveMessage(InputStream inputStream, OutputStream outputStream,
      ExecutionContext executionContext) throws IOException {
    try {
      processOneMessage(inputStream, outputStream, executionContext);
    } catch (InvalidProtocolMessageException e) {
      throw new IOException(e);
    }
  }