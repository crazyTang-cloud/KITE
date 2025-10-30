	public void addTimestamp(String recordID) {
		Long currentTime = System.currentTimeMillis();
		recordTimestamps.put(recordID, currentTime);

		if (recordsByTime.containsKey(currentTime)) {
			recordsByTime.get(currentTime).add(recordID);
		} else {
			Set<String> recordSet = new HashSet<String>();
			recordSet.add(recordID);
			recordsByTime.put(currentTime, recordSet);
		}
	}