	public StreamRecord removeRecord(String recordID) {
		ackCounter.remove(recordID);

		recordsByTime.get(recordTimestamps.remove(recordID)).remove(recordID);

		log.trace("Record removed from buffer: " + recordID);

		return recordBuffer.remove(recordID);
	}