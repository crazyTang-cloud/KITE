	public void selectChannels(T record, boolean[] channelFlags) {
		if(channelFlags.length == 0){
			return;
		}
		this.nextChannelToSendTo = (this.nextChannelToSendTo + 1) % channelFlags.length;
		channelFlags[this.nextChannelToSendTo] = true;

	}