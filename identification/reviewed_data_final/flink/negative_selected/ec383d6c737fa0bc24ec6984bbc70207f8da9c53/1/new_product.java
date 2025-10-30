	public void finalizeGlobal(int parallelism) throws IOException {
		StorageDescriptor jobSD = hiveTablePartition.getStorageDescriptor();
		Path stagingDir = new Path(jobSD.getLocation());
		FileSystem fs = stagingDir.getFileSystem(jobConf);
		try (HiveMetastoreClientWrapper client = HiveMetastoreClientFactory.create(new HiveConf(jobConf, HiveConf.class), hiveVersion)) {
			Table table = client.getTable(databaseName, tableName);
			if (!isDynamicPartition) {
				commitJob(stagingDir.toString());
			}
			if (isPartitioned) {
				if (isDynamicPartition) {
					FileStatus[] generatedParts = HiveStatsUtils.getFileStatusRecurse(stagingDir,
						partitionColumns.size() - hiveTablePartition.getPartitionSpec().size(), fs);
					for (FileStatus part : generatedParts) {
						commitJob(part.getPath().toString());
						LinkedHashMap<String, String> fullPartSpec = new LinkedHashMap<>();
						Warehouse.makeSpecFromName(fullPartSpec, part.getPath());
						loadPartition(part.getPath(), table, fullPartSpec, client);
					}
				} else {
					LinkedHashMap<String, String> partSpec = new LinkedHashMap<>();
					for (String partCol : hiveTablePartition.getPartitionSpec().keySet()) {
						partSpec.put(partCol, hiveTablePartition.getPartitionSpec().get(partCol).toString());
					}
					loadPartition(stagingDir, table, partSpec, client);
				}
			} else {
				moveFiles(stagingDir, new Path(table.getSd().getLocation()));
			}
		} catch (TException e) {
			throw new CatalogException("Failed to query Hive metaStore", e);
		} finally {
			fs.delete(stagingDir, true);
		}
	}