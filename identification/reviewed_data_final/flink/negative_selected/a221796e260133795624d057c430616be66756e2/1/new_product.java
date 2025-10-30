	public int[] selectChannels(SerializationDelegate<StreamRecord<T>> record,
			int numberOfOutputChannels) {
		returnArray[0] = Math.abs(record.getInstance().getKey(keySelector).hashCode()
				% numberOfOutputChannels);

		return returnArray;
	}