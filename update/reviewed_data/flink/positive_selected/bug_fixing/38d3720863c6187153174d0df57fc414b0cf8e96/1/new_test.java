	public void testConfigurationPassing() throws Exception {
		final Configuration configuration = new Configuration();

		final String localhost = "localhost";
		final int port = 1234;

		configuration.setString(JobManagerOptions.ADDRESS, localhost);
		configuration.setInteger(JobManagerOptions.PORT, port);

		final DefaultCLI defaultCLI = new DefaultCLI(configuration);

		final String[] args = {};

		CommandLine commandLine = defaultCLI.parseCommandLineOptions(args, false);

		final InetSocketAddress expectedAddress = new InetSocketAddress(localhost, port);

		final StandaloneClusterDescriptor clusterDescriptor = defaultCLI.createClusterDescriptor(commandLine);

		final ClusterClient<?> clusterClient = clusterDescriptor.retrieve(defaultCLI.getClusterId(commandLine));

		Assert.assertEquals(expectedAddress, clusterClient.getJobManagerAddress());
	}