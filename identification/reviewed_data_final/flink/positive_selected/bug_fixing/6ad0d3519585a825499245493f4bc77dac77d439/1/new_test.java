	public void testGetRedirectAddressWithLocalAkkaPath() throws Exception {
		JobManagerGateway jobManagerGateway = mock(JobManagerGateway.class);
		when(jobManagerGateway.getAddress()).thenReturn("akka://flink/user/foobar");

		Optional<CompletableFuture<String>> redirectingAddress = HandlerRedirectUtils.getRedirectAddress(
			localJobManagerAddress,
			jobManagerGateway,
			Time.seconds(3L));

		Assert.assertFalse(redirectingAddress.isPresent());
	}