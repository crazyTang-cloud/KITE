	public TableSource<Row> createTableSource(ObjectPath tablePath, CatalogTable table) {
		Preconditions.checkNotNull(table);
		Preconditions.checkArgument(table instanceof CatalogTableImpl);

		boolean isGeneric = Boolean.valueOf(table.getProperties().get(CatalogConfig.IS_GENERIC));

		if (!isGeneric) {
			return createInputFormatTableSource(tablePath, table);
		} else {
			return TableFactoryUtil.findAndCreateTableSource(table);
		}
	}