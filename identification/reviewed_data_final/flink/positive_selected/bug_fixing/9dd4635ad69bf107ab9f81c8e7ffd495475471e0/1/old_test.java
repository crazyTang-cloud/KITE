	public void testGetStatisticsNonExistingFile() {
		try {
			final Configuration config = new Configuration();
			config.setString(FileInputFormat.FILE_PARAMETER_KEY, "file:///some/none/existing/directory/");
			final DummyFileInputFormat format = new DummyFileInputFormat();
			format.configure(config);
			
			BaseStatistics stats = format.getStatistics(null);
			Assert.assertNull("The file statistics should be null.", stats);
		} catch (Exception ex) {
			ex.printStackTrace();
			Assert.fail(ex.getMessage());
		}
	}