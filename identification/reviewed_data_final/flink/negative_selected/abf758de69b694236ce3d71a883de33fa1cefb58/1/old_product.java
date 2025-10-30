	public void ackRecord(String recordID) {
		if (ackCounter.containsKey(recordID)) {
			int ackCount = ackCounter.get(recordID) - 1;

			if (ackCount == 0) {
				removeRecord(recordID);
			} else {
				ackCounter.put(recordID, ackCount);
			}
		}
		// timeoutRecords(System.currentTimeMillis());
	}