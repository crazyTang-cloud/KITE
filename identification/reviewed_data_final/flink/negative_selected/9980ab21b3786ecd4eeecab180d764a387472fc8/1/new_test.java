	public void testStatistics() throws Exception {
		// Table related
		catalog.createDatabase(db1, createDb(), false);
		CatalogTable table = createTable();
		catalog.createTable(path1, table, false);

		CatalogTestUtil.checkEquals(catalog.getTableStatistics(path1), CatalogTableStatistics.UNKNOWN);
		CatalogTestUtil.checkEquals(catalog.getTableColumnStatistics(path1), CatalogColumnStatistics.UNKNOWN);

		CatalogTableStatistics tableStatistics = new CatalogTableStatistics(5, 2, 100, 575);
		catalog.alterTableStatistics(path1, tableStatistics, false);
		CatalogTestUtil.checkEquals(tableStatistics, catalog.getTableStatistics(path1));
		CatalogColumnStatistics columnStatistics = createColumnStats();
		catalog.alterTableColumnStatistics(path1, columnStatistics, false);
		CatalogTestUtil.checkEquals(columnStatistics, catalog.getTableColumnStatistics(path1));

		// Partition related
		catalog.createDatabase(db2, createDb(), false);
		CatalogTable table2 = createPartitionedTable();
		catalog.createTable(path2, table2, false);
		CatalogPartitionSpec partitionSpec = createPartitionSpec();
		catalog.createPartition(path2, partitionSpec, createPartition(), false);

		CatalogTestUtil.checkEquals(catalog.getPartitionStatistics(path2, partitionSpec), CatalogTableStatistics.UNKNOWN);
		CatalogTestUtil.checkEquals(catalog.getPartitionColumnStatistics(path2, partitionSpec), CatalogColumnStatistics.UNKNOWN);

		catalog.alterPartitionStatistics(path2, partitionSpec, tableStatistics, false);
		CatalogTestUtil.checkEquals(tableStatistics, catalog.getPartitionStatistics(path2, partitionSpec));
		catalog.alterPartitionColumnStatistics(path2, partitionSpec, columnStatistics, false);
		CatalogTestUtil.checkEquals(columnStatistics, catalog.getPartitionColumnStatistics(path2, partitionSpec));

		// Clean up
		catalog.dropTable(path1, false);
		catalog.dropDatabase(db1, false);
		catalog.dropTable(path2, false);
		catalog.dropDatabase(db2, false);
	}