	public T getRecord(T reuse, int logicalPosition) throws IOException {
		return getRecordFromBuffer(reuse, readPointer(logicalPosition));
	}