	StreamRecord removeRecord(String recordID) {
		StreamRecord recordToRemove = null;
		ackCounter.remove(recordID);
		try {
			recordsByTime.get(recordTimestamps.remove(recordID)).remove(recordID);
			recordToRemove = recordBuffer.remove(recordID);
			log.trace("Record removed from buffer: " + recordID);
		} catch (NullPointerException e) {

		} catch (Exception e) {
			log.error("Cannot remove record from buffer: " + recordID, e);
		}
		return recordToRemove;
	}