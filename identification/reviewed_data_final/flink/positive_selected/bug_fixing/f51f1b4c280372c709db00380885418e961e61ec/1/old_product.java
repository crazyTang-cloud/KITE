	public void getRecord(T target, int logicalPosition) throws IOException {
		getRecordFromBuffer(target, readPointer(logicalPosition));
	}