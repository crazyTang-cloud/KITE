	public StreamRecord popRecord(String recordID) {
		System.out.println("Pop ID: " + recordID);
		return removeRecord(recordID);
	}