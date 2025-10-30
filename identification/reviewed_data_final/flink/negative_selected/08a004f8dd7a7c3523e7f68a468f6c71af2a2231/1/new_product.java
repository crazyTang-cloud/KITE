	public void invoke() throws Exception {
		// TODO: Replace SpillingResetableIterator by a strategy with a reading
		// and a sending thread.
		// Sending should start while records are read and buffered
		// Order preserving and destroying strategies possible.

		LOG.info("Start PACT code: " + this.getEnvironment().getTaskName() + " ("
			+ (this.getEnvironment().getIndexInSubtaskGroup() + 1) + "/"
			+ this.getEnvironment().getCurrentNumberOfSubtasks() + ")");

		// obtain task manager's memory manager
		final MemoryManager memoryManager = getEnvironment().getMemoryManager();
		// obtain task manager's io manager
		final IOManager ioManager = getEnvironment().getIOManager();

		tempIterator = null;
		try {
			// obtain SpillingResettableIterator to dump pairs to disk and read again
			tempIterator = new SpillingResettableIterator<KeyValuePair<Key, Value>>(memoryManager, ioManager, reader,
				this.availableMemory, new KeyValuePairDeserializer<Key, Value>(stub.getOutKeyType(), stub.getOutValueType()),
				this);

			LOG.debug("Start temping records: " + this.getEnvironment().getTaskName() + " ("
				+ (this.getEnvironment().getIndexInSubtaskGroup() + 1) + "/"
				+ this.getEnvironment().getCurrentNumberOfSubtasks() + ")");

			// open SpillingResettableIterator
			// all input pairs are consumed and written to disk.
			tempIterator.open();
			
			LOG.debug("Finished temping records: " + this.getEnvironment().getTaskName() + " ("
				+ (this.getEnvironment().getIndexInSubtaskGroup() + 1) + "/"
				+ this.getEnvironment().getCurrentNumberOfSubtasks() + ")");

			LOG.debug("Start serving records: " + this.getEnvironment().getTaskName() + " ("
				+ (this.getEnvironment().getIndexInSubtaskGroup() + 1) + "/"
				+ this.getEnvironment().getCurrentNumberOfSubtasks() + ")");

			// all read pairs from SpillingResettableIterator (from disk)
			while (!this.taskCanceled && tempIterator.hasNext()) {
				// read next pair
				KeyValuePair<Key, Value> pair = tempIterator.next();
				// forward pair to output writer
				writer.emit(pair);
			}

			if(!this.taskCanceled) {
				LOG.debug("Finished serving records: " + this.getEnvironment().getTaskName() + " ("
					+ (this.getEnvironment().getIndexInSubtaskGroup() + 1) + "/"
					+ this.getEnvironment().getCurrentNumberOfSubtasks() + ")");
			}

		} catch (MemoryAllocationException mae) {
			throw new RuntimeException("Unable to obtain SpillingResettableIterator for TempTask", mae);
		} catch (ServiceException se) {
			throw new RuntimeException(se);
		} catch (IOException ioe) {
			throw new RuntimeException(ioe);
		} catch (Exception ie) {
			if(!this.taskCanceled) {
				LOG.error("Unexpected ERROR in PACT code: " + this.getEnvironment().getTaskName() + " ("
					+ (this.getEnvironment().getIndexInSubtaskGroup() + 1) + "/"
					+ this.getEnvironment().getCurrentNumberOfSubtasks() + ")");
				throw ie;
			}
		} finally {

			if(tempIterator != null) {
				// close SpillingResettableIterator
				tempIterator.close();
			}
		}

		if(!this.taskCanceled) {
			LOG.info("Finished PACT code: " + this.getEnvironment().getTaskName() + " ("
				+ (this.getEnvironment().getIndexInSubtaskGroup() + 1) + "/"
				+ this.getEnvironment().getCurrentNumberOfSubtasks() + ")");
		} else {
			LOG.warn("Finished PACT code: " + this.getEnvironment().getTaskName() + " ("
				+ (this.getEnvironment().getIndexInSubtaskGroup() + 1) + "/"
				+ this.getEnvironment().getCurrentNumberOfSubtasks() + ")");
		}
	}