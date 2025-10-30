	public void testExceptionOnCreateCacheDirectoryFailureNoJob() throws IOException {
		// Should throw an Exception
		BlobUtils.getStorageLocation(new File(blobUtilsTestDirectory, CANNOT_CREATE_THIS), null, new BlobKey());
	}