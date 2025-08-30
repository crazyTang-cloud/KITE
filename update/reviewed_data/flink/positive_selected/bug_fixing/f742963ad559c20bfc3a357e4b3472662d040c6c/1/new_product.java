	public int[] selectChannels(StreamRecord record, int numberOfOutputChannels) {
		if (set) {
			return returnArray;
		} else {
			this.returnArray = new int[numberOfOutputChannels];
			for (int i = 0; i < numberOfOutputChannels; i++) {
				returnArray[i] = i;
			}
			set = true;
			return returnArray;
		}
	}