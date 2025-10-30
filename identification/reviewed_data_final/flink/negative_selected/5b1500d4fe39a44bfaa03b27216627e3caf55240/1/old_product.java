		public void disconnected(SchedulerDriver driver) {
			runAsync(new Runnable() {
				@Override
				public void run() {
					MesosResourceManager.this.disconnected(new Disconnected());
				}
			});
		}