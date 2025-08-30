	public void testRecovery() {

		final String tmpDir = ServerTestUtils.getTempDir();
		final ChannelCheckpoint channelCheckpoint = new ChannelCheckpoint(VERTEX_ID, SOURCE_CHANNEL_ID, tmpDir);

		// Mock behavior of internal objects
		/*when(this.byteBufferedChannelManager.getFileBufferManager()).thenReturn(this.fileBufferManager);
		when(
			this.byteBufferedChannelManager.registerIncomingConnection(Matchers.any(IncomingConnectionID.class),
				Matchers.any(ReadableByteChannel.class))).thenReturn(this.incomingConnection);*/

		try {
			doThrow(new EOFException()).when(this.incomingConnection).read();
		} catch (IOException ioe) {
			fail(ioe.getMessage());
		}

		try {

			final TransferEnvelope transferEnvelope = generateTransferEnvelope(SOURCE_CHANNEL_ID, TARGET_CHANNEL_ID, 0);
			channelCheckpoint.addToCheckpoint(transferEnvelope);

			channelCheckpoint.makePersistent();
			channelCheckpoint.markChannelCheckpointAsFinished();

			channelCheckpoint.recover(this.networkConnectionManager, this.fileBufferManager);
		} catch (IOException ioe) {
			fail(ioe.getMessage());
		} finally {
			channelCheckpoint.discard();
		}
	}