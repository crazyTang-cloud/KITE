	public ClusterDescriptor<StandaloneClusterClient> createClusterDescriptor(
			CommandLine commandLine) throws FlinkException {
		final Configuration effectiveConfiguration = applyCommandLineOptionsToConfiguration(commandLine);

		return new StandaloneClusterDescriptor(effectiveConfiguration);
	}