  <K> List<ColumnValue> getColumnToValueList(Connection connection, RegionMapping regionMapping,
      K key, PdxInstance value, Operation operation) {
    String tableName = regionMapping.getRegionToTableName();
    TableMetaDataView tableMetaData =
        this.tableMetaDataManager.getTableMetaDataView(connection, tableName);
    String keyColumnName = tableMetaData.getKeyColumnName();
    ColumnValue keyColumnValue =
        new ColumnValue(true, keyColumnName, key, tableMetaData.getColumnDataType(keyColumnName));

    if (operation.isDestroy() || operation.isGet()) {
      return Collections.singletonList(keyColumnValue);
    }

    List<ColumnValue> result =
        createColumnValueList(tableMetaData, regionMapping, value, keyColumnName);
    result.add(keyColumnValue);
    return result;
  }