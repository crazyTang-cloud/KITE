		public void jobManagerGainedLeadership(
			final JobID jobId,
			final JobMasterGateway jobManagerGateway,
			final UUID jobLeaderId,
			final JMTMRegistrationSuccess registrationMessage) {
			runAsync(new Runnable() {
				@Override
				public void run() {
					establishJobManagerConnection(
						jobId,
						jobManagerGateway,
						jobLeaderId,
						registrationMessage);
				}
			});
		}