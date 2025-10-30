	public void clearBuffers() {
		for (int targetChannel = 0; targetChannel < numChannels; targetChannel++) {
			closeBufferBuilder(targetChannel);
		}
	}