	public int[] selectChannels(StreamRecord record, int numberOfOutputChannels) {
		int[] returnChannels = new int[numberOfOutputChannels];
		for (int i = 0; i < numberOfOutputChannels; i++) {
			returnChannels[i] = i;
		}
		return returnChannels;
	}