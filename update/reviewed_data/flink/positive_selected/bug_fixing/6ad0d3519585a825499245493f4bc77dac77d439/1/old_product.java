	public static String getRedirectAddress(
			String localJobManagerAddress,
			JobManagerGateway jobManagerGateway,
			Time timeout) throws Exception {

		final String leaderAddress = jobManagerGateway.getAddress();

		final String jobManagerName = localJobManagerAddress.substring(localJobManagerAddress.lastIndexOf("/") + 1);

		if (!localJobManagerAddress.equals(leaderAddress) &&
			!leaderAddress.equals(AkkaUtils.getLocalAkkaURL(jobManagerName))) {
			// We are not the leader and need to redirect
			final String hostname = jobManagerGateway.getHostname();

			final CompletableFuture<Integer> webMonitorPortFuture = jobManagerGateway.requestWebPort(timeout);
			final int webMonitorPort = webMonitorPortFuture.get(timeout.toMilliseconds(), TimeUnit.MILLISECONDS);
			return String.format("%s:%d", hostname, webMonitorPort);
		} else {
			return null;
		}
	}