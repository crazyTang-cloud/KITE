  <K> List<ColumnValue> getColumnToValueList(TableMetaDataView tableMetaData,
      RegionMapping regionMapping, K key, PdxInstance value, Operation operation) {
    String keyColumnName = tableMetaData.getKeyColumnName();
    ColumnValue keyColumnValue =
        new ColumnValue(true, keyColumnName, key, tableMetaData.getColumnDataType(keyColumnName));

    if (operation.isDestroy() || operation.isGet()) {
      return Collections.singletonList(keyColumnValue);
    }

    List<ColumnValue> result = createColumnValueList(tableMetaData, regionMapping, value);
    result.add(keyColumnValue);
    return result;
  }