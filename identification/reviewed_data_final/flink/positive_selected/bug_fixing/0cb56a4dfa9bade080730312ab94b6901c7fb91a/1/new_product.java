	public void start() throws IOException {
		client.init(nettyProtocol, bufferPool);
		server.init(nettyProtocol, bufferPool);
	}