	public void testInsertOverwrite() throws Exception {
		String dbName = "default";
		String tblName = "dest";
		RowTypeInfo rowTypeInfo = createDestTable(dbName, tblName, 0);
		ObjectPath tablePath = new ObjectPath(dbName, tblName);
		Table hiveTable = hiveCatalog.getHiveTable(tablePath);

		// write some data and verify
		HiveTableOutputFormat outputFormat = createHiveTableOutputFormat(tablePath, hiveTable, rowTypeInfo, null, false);
		outputFormat.open(0, 1);
		List<Row> toWrite = generateRecords(5);
		writeRecords(toWrite, outputFormat);
		outputFormat.close();
		outputFormat.finalizeGlobal(1);
		verifyWrittenData(new Path(hiveTable.getSd().getLocation(), "0"), toWrite, 0);

		// write some data to overwrite existing data and verify
		outputFormat = createHiveTableOutputFormat(tablePath, hiveTable, rowTypeInfo, null, true);
		outputFormat.open(0, 1);
		toWrite = generateRecords(3);
		writeRecords(toWrite, outputFormat);
		outputFormat.close();
		outputFormat.finalizeGlobal(1);
		verifyWrittenData(new Path(hiveTable.getSd().getLocation(), "0"), toWrite, 0);

		hiveCatalog.dropTable(tablePath, false);
	}