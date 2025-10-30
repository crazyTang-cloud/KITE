	public void pushBack(List<StreamRecord<T>> array) {
		buffer.add(array);
		currentRecordCount += 1;
	}