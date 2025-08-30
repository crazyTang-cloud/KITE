	public static Optional<CompletableFuture<String>> getRedirectAddress(
			String localJobManagerAddress,
			RestfulGateway restfulGateway,
			Time timeout) throws Exception {

		final String leaderAddress = restfulGateway.getAddress();

		final String jobManagerName = localJobManagerAddress.substring(localJobManagerAddress.lastIndexOf("/") + 1);

		if (!localJobManagerAddress.equals(leaderAddress) &&
			!leaderAddress.equals(AkkaUtils.getLocalAkkaURL(jobManagerName))) {

			return Optional.of(restfulGateway.requestRestAddress(timeout));

		} else {
			return Optional.empty();
		}
	}