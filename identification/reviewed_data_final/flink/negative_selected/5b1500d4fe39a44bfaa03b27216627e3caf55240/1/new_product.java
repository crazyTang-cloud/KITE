		public void disconnected(SchedulerDriver driver) {
			runAsyncWithoutFencing(new Runnable() {
				@Override
				public void run() {
					MesosResourceManager.this.disconnected(new Disconnected());
				}
			});
		}