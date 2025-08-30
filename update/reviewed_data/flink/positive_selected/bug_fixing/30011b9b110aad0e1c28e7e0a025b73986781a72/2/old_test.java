	public void testConfigurationPassing() throws Exception {
		final DefaultCLI defaultCLI = new DefaultCLI();

		final String configurationDirectory = temporaryFolder.newFolder().getAbsolutePath();
		final String[] args = {};

		CommandLine commandLine = defaultCLI.parseCommandLineOptions(args, false);

		final String localhost = "localhost";
		final int port = 1234;
		final Configuration configuration = new Configuration();

		configuration.setString(JobManagerOptions.ADDRESS, localhost);
		configuration.setInteger(JobManagerOptions.PORT, port);

		final InetSocketAddress expectedAddress = new InetSocketAddress(localhost, port);

		final ClusterDescriptor<?> clusterDescriptor = defaultCLI.createClusterDescriptor(
			configuration,
			configurationDirectory,
			commandLine);

		final ClusterClient clusterClient = clusterDescriptor.retrieve(defaultCLI.getClusterId(
			configuration,
			commandLine));

		Assert.assertEquals(expectedAddress, clusterClient.getJobManagerAddress());
	}