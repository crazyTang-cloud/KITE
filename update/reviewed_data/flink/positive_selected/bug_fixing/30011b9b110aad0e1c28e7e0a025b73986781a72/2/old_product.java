	public ClusterDescriptor<StandaloneClusterClient> createClusterDescriptor(
			Configuration configuration,
			String configurationDirectory,
			CommandLine commandLine) {
		final Configuration effectiveConfiguration = applyCommandLineOptionsToConfiguration(configuration, commandLine);

		return new StandaloneClusterDescriptor(effectiveConfiguration);
	}