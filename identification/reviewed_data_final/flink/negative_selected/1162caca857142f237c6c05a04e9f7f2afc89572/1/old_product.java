	public int[] selectChannels(SerializationDelegate<StreamRecord<T>> record,
			int numberOfOutputChannels) {
		returnArray[0] = Math.abs(record.getInstance().getTuple().getField(keyPosition).hashCode())
				% numberOfOutputChannels;
		return returnArray;
	}