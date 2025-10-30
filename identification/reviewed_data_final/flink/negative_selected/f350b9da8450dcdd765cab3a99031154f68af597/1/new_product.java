	public StreamRecord popRecord(String recordID) {
		System.out.println("Pop ID: " + recordID);
		StreamRecord record = recordBuffer.get(recordID);
		removeRecord(recordID);
		return record;
	}