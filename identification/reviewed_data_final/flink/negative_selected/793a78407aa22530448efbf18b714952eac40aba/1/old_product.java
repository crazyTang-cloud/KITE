		public void start() {
			LOG.debug("registering periodic watermark timer with interval {}", interval);
			timerService.registerTimer(timerService.getCurrentProcessingTime() + interval, this);
		}