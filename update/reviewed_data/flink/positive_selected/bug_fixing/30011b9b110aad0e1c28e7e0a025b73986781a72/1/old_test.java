	public void testFlip6Switch() throws CliArgsException {
		final String[] args = {"-flip6"};
		final Flip6DefaultCLI flip6DefaultCLI = new Flip6DefaultCLI();

		final Options options = new Options();
		flip6DefaultCLI.addGeneralOptions(options);
		flip6DefaultCLI.addRunOptions(options);

		final CommandLine commandLine = CliFrontendParser.parse(options, args, false);

		Assert.assertTrue(commandLine.hasOption(Flip6DefaultCLI.FLIP_6.getOpt()));
		Assert.assertTrue(flip6DefaultCLI.isActive(commandLine, new Configuration()));
	}