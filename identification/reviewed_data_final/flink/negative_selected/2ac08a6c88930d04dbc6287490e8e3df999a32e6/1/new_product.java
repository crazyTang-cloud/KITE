	public void shutdown() {
		try {
			for (TaskManager taskManager: taskManagers){
				try {
					taskManager.shutdown();
				}
				catch (Throwable t) {
					// log and continue in any case
					// we initialize the log lazily, because this is the only place we log
					// and most likely we never log.
					LoggerFactory.getLogger(LocalInstanceManager.class).error("Error shutting down local embedded TaskManager.", t);
				}
			}
		} finally {
			this.taskManagers.clear();
			super.shutdown();
		}
	}