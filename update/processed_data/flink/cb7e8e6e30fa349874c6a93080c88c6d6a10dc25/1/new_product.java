	public synchronized void recover(final NetworkConnectionManager networkConnectionManager,
			final FileBufferManager fileBufferManager) {

		if (!this.checkpointFinished) {
			LOG.error("Checkpoint is not finished!");
		}

		if (this.fileChannel.isOpen()) {
			LOG.error("File channel is still open!");
		}

		// The name of the file which contains the checkpoint
		final String filename = getFilename();

		// Open file channel for recovery
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(filename);
		} catch (IOException ioe) {
			LOG.error(ioe);
			return;
		}

		// Register an external data source at the file buffer manager
		try {
			fileBufferManager.registerExternalDataSourceForChannel(
				this.sourceChannelID,
				filename);
		} catch (IOException ioe) {
			LOG.error(ioe);
		}

		this.fileChannel = fis.getChannel();

		final IncomingConnectionID connectionID = new IncomingConnectionID(filename);

		// Start recovering
		final IncomingConnection incomingConnection = networkConnectionManager.registerIncomingConnection(connectionID,
			this.fileChannel);

		try {
			while (true) {
				incomingConnection.read();
			}
		} catch (EOFException e) {
			// EOF Exception is expected here
		} catch (IOException e) {
			incomingConnection.reportTransmissionProblem(null, e);
			// TODO: Unregister external data source
			return;
		}

		// TODO: Unregister external data source
		incomingConnection.closeConnection(null);
	}