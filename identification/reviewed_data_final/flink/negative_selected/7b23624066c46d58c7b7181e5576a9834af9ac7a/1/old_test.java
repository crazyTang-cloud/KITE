	public void testLibraryCacheManagerJobCleanup() throws IOException, InterruptedException {

		JobID jid = new JobID();
		List<BlobKey> keys = new ArrayList<BlobKey>();
		BlobServer server = null;
		BlobLibraryCacheManager libraryCacheManager = null;

		final byte[] buf = new byte[128];

		try {
			Configuration config = new Configuration();
			config.setString(BlobServerOptions.STORAGE_DIRECTORY,
				temporaryFolder.newFolder().getAbsolutePath());

			server = new BlobServer(config, new VoidBlobStore());
			InetSocketAddress blobSocketAddress = new InetSocketAddress(server.getPort());
			BlobClient bc = new BlobClient(blobSocketAddress, config);

			// TODO: make use of job-related BLOBs after adapting the BlobLibraryCacheManager
			JobID jobId = null;

			keys.add(bc.put(jobId, buf));
			buf[0] += 1;
			keys.add(bc.put(jobId, buf));

			bc.close();

			long cleanupInterval = 1000L;
			libraryCacheManager = new BlobLibraryCacheManager(server, cleanupInterval);
			libraryCacheManager.registerJob(jid, keys, Collections.<URL>emptyList());

			assertEquals(2, checkFilesExist(jobId, keys, server, true));
			assertEquals(2, libraryCacheManager.getNumberOfCachedLibraries());
			assertEquals(1, libraryCacheManager.getNumberOfReferenceHolders(jid));

			libraryCacheManager.unregisterJob(jid);

			// because we cannot guarantee that there are not thread races in the build system, we
			// loop for a certain while until the references disappear
			{
				long deadline = System.currentTimeMillis() + 30000;
				do {
					Thread.sleep(500);
				}
				while (libraryCacheManager.getNumberOfCachedLibraries() > 0 &&
					System.currentTimeMillis() < deadline);
			}

			// this fails if we exited via a timeout
			assertEquals(0, libraryCacheManager.getNumberOfCachedLibraries());
			assertEquals(0, libraryCacheManager.getNumberOfReferenceHolders(jid));

			// the blob cache should no longer contain the files
			assertEquals(0, checkFilesExist(jobId, keys, server, false));

			try {
				if (jobId == null) {
					server.getFile(keys.get(0));
				} else {
					server.getFile(jobId, keys.get(0));
				}
				fail("BLOB should have been deleted");
			} catch (IOException e) {
				// expected
			}
			try {
				if (jobId == null) {
					server.getFile(keys.get(1));
				} else {
					server.getFile(jobId, keys.get(1));
				}
				fail("BLOB should have been deleted");
			} catch (IOException e) {
				// expected
			}
		}
		catch (Exception e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
		finally {
			if (server != null) {
				server.close();
			}

			if (libraryCacheManager != null) {
				try {
					libraryCacheManager.shutdown();
				}
				catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}