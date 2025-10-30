	public TableSource<Row> createTableSource(CatalogTable table) {
		Preconditions.checkNotNull(table);
		Preconditions.checkArgument(table instanceof HiveCatalogTable || table instanceof GenericCatalogTable);

		if (table instanceof HiveCatalogTable) {
			return createInputFormatTableSource((HiveCatalogTable) table);
		} else if (table instanceof GenericCatalogTable) {
			return TableFactoryUtil.findAndCreateTableSource(table);
		} else {
			throw new CatalogException(String.format("Unknown table type %s", table.getClass()));
		}
	}