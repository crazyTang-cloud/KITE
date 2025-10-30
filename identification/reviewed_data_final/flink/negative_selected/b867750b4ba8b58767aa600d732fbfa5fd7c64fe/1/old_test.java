	public void testCsvTable() throws Exception {
		TableSchema schema = TableSchema.builder()
			.field("name", DataTypes.STRING())
			.field("age", DataTypes.INT())
			.build();

		Map<String, String> properties = new HashMap<>();
		properties.put(CatalogConfig.IS_GENERIC, String.valueOf(true));
		properties.put("connector.type", "filesystem");
		properties.put("connector.path", "/tmp");
		properties.put("connector.property-version", "1");
		properties.put("update-mode", "append");

		properties.put("format.type", "csv");
		properties.put("format.property-version", "1");
		properties.put("format.fields.0.name", "name");
		properties.put("format.fields.0.type", "STRING");
		properties.put("format.fields.1.name", "age");
		properties.put("format.fields.1.type", "INT");

		catalog.createDatabase("mydb", new CatalogDatabaseImpl(new HashMap<>(), ""), true);
		ObjectPath path = new ObjectPath("mydb", "mytable");
		CatalogTable table = new CatalogTableImpl(schema, properties, "csv table");
		catalog.createTable(path, table, true);
		Optional<TableFactory> opt = catalog.getTableFactory();
		assertTrue(opt.isPresent());
		HiveTableFactory tableFactory = (HiveTableFactory) opt.get();
		TableSource tableSource = tableFactory.createTableSource(path, table);
		assertTrue(tableSource instanceof StreamTableSource);
		TableSink tableSink = tableFactory.createTableSink(path, table);
		assertTrue(tableSink instanceof StreamTableSink);
	}