	public void testManualConfigurationOverride() throws Exception {
		final String localhost = "localhost";
		final int port = 1234;
		final Configuration configuration = new Configuration();

		configuration.setString(JobManagerOptions.ADDRESS, localhost);
		configuration.setInteger(JobManagerOptions.PORT, port);

		final DefaultCLI defaultCLI = new DefaultCLI(configuration);

		final String manualHostname = "123.123.123.123";
		final int manualPort = 4321;
		final String[] args = {"-m", manualHostname + ':' + manualPort};

		CommandLine commandLine = defaultCLI.parseCommandLineOptions(args, false);

		final StandaloneClusterDescriptor clusterDescriptor = defaultCLI.createClusterDescriptor(commandLine);

		final ClusterClient<?> clusterClient = clusterDescriptor.retrieve(defaultCLI.getClusterId(commandLine));

		final InetSocketAddress expectedAddress = new InetSocketAddress(manualHostname, manualPort);

		Assert.assertEquals(expectedAddress, clusterClient.getJobManagerAddress());
	}