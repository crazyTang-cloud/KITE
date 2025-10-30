	static File getStorageLocation(
			File storageDir, @Nullable JobID jobId, BlobKey key) {
		File file = new File(getStorageLocationPath(storageDir.getAbsolutePath(), jobId, key));

		mkdirTolerateExisting(file.getParentFile());

		return file;
	}