	public void testExceptionOnCreateStorageDirectoryFailure() {

		// Configure a non existing directory
		Configuration config = new Configuration();
		config.setString(ConfigConstants.BLOB_STORAGE_DIRECTORY_KEY, "/cannot-create-this");

		GlobalConfiguration.includeConfiguration(config);

		// Should throw an Exception
		BlobUtils.initStorageDirectory();
	}