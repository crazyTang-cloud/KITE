  public void receiveMessage(InputStream inputStream, OutputStream outputStream,
      InternalCache cache) throws IOException {
    try {
      processOneMessage(inputStream, outputStream, cache);
    } catch (InvalidProtocolMessageException e) {
      throw new IOException(e);
    }
  }