	public static List<BlobKey> uploadJarFiles(InetSocketAddress serverAddress,
			Configuration clientConfig, List<Path> jars) throws IOException {
		if (jars.isEmpty()) {
			return Collections.emptyList();
		} else {
			List<BlobKey> blobKeys = new ArrayList<>();

			try (BlobClient blobClient = new BlobClient(serverAddress, clientConfig)) {
				for (final Path jar : jars) {
					final FileSystem fs = jar.getFileSystem();
					FSDataInputStream is = null;
					try {
						is = fs.open(jar);
						final BlobKey key = blobClient.put(is);
						blobKeys.add(key);
					} finally {
						if (is != null) {
							is.close();
						}
					}
				}
			}

			return blobKeys;
		}
	}