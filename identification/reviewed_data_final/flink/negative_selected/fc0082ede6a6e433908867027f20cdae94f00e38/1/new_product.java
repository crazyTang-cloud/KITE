	public void reset()
	{
		try {
			this.next = null;
			if (fitsIntoMem) {
				if (currentBuffer != usedBuffers)
					inputBuffers.get(currentBuffer).rewind();
				currentBuffer = 0;
			} else {
				ioReader.close();
				ioReader = ioManager.createChannelReader(bufferID, memorySegments, false); // reopen
			}
		}
		catch (IOException e) {
			throw new RuntimeException(e);
		}
		if (LOG.isDebugEnabled())
			LOG.debug("Iterator reset, deserialized " + count + " objects in previous run.");
		count = 0;
	}