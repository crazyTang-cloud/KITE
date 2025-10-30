	public TableSink<Row> createTableSink(ObjectPath tablePath, CatalogTable table) {
		Preconditions.checkNotNull(table);
		Preconditions.checkArgument(table instanceof CatalogTableImpl);

		boolean isGeneric = Boolean.valueOf(table.getProperties().get(CatalogConfig.IS_GENERIC));

		if (!isGeneric) {
			return createOutputFormatTableSink(tablePath, (CatalogTableImpl) table);
		} else {
			return TableFactoryUtil.findAndCreateTableSink(table);
		}
	}