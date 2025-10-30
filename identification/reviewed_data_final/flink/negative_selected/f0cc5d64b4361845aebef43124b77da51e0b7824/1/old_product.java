	public int[] selectChannels(SerializationDelegate<StreamRecord<T>> record,
			int numberOfOutputChannels) {
		returnArray[0] = currentChannelIndex;
		currentChannelIndex = (currentChannelIndex + 1) % numberOfOutputChannels;
		return returnArray;
	}