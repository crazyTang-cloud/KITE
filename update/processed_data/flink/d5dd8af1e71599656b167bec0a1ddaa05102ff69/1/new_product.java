	public int[] selectChannels(T record, int numberOfOutpuChannels) {
	
		this.nextChannelToSendTo[0] = (this.nextChannelToSendTo[0] + 1) % numberOfOutpuChannels;
		
		return this.nextChannelToSendTo;
	}