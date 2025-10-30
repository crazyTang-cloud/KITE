	public void registerEventTimeTimer(N namespace, long time) {
		eventTimeTimersQueue.scheduleTimer(time, (K) keyContext.getCurrentKey(), namespace);
	}