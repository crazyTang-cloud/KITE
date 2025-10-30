	public void addTimestamp(String recordID) {
		Long currentTime = System.currentTimeMillis();
		recordTimestamps.put(recordID, currentTime);
		
		Set<String> recordSet = recordsByTime.get(currentTime);
		
		if (recordSet != null) {
			recordSet.add(recordID);
		} else {
			recordSet = new HashSet<String>();
			recordSet.add(recordID);
			recordsByTime.put(currentTime, recordSet);
		}
	}