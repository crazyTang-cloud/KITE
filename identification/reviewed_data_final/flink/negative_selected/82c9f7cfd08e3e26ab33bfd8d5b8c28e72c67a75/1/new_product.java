	public int[] selectChannels(StreamRecord<Tuple> record, int numberOfOutputChannels) {
		returnArray[0] = random.nextInt(numberOfOutputChannels);
		return returnArray;
	}