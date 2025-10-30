	public void addRecord(StreamRecord streamRecord) {
		String id = streamRecord.getId();
		recordBuffer.put(id, streamRecord.copy());
		ackCounter.put(id, numberOfOutputs);
		
		ackMap.put(id,numberOfOutputChannels.clone());
		
		addTimestamp(id);
		log.trace("Record added to buffer: " + id);
	}