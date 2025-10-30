  protected void doOneMessage() {
    try {
      Socket socket = this.getSocket();
      InputStream inputStream = socket.getInputStream();
      OutputStream outputStream = socket.getOutputStream();

      if (!authenticator.isAuthenticated()) {
        authenticator.authenticate(inputStream, outputStream, securityManager);
      } else {
        messageHandler.receiveMessage(inputStream, outputStream, new MessageExecutionContext(
            this.getCache(), authenticator.getAuthorizer(), messageHandler.getStatistics()));
      }
    } catch (EOFException e) {
      this.setFlagProcessMessagesAsFalse();
      setClientDisconnectedException(e);
      logger.debug("Encountered EOF while processing message: {}", e);
    } catch (IOException e) {
      logger.warn(e);
      this.setFlagProcessMessagesAsFalse();
      setClientDisconnectedException(e);
    } finally {
      acceptor.getClientHealthMonitor().receivedPing(this.clientProxyMembershipID);
    }
  }