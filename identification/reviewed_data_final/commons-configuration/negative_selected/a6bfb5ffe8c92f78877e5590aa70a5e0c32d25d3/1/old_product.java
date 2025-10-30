    public Object getProperty(final String key)
    {
        JdbcOperation<Object> op = new JdbcOperation<Object>(EVENT_READ_PROPERTY, key, null)
        {
            @Override
            protected Object performOperation() throws SQLException
            {
                ResultSet rs = openResultSet(String.format(
                        SQL_GET_PROPERTY, table, keyColumn), true, key);

                List<Object> results = new ArrayList<Object>();
                while (rs.next())
                {
                    Object value = rs.getObject(valueColumn);
                    if (isDelimiterParsingDisabled())
                    {
                        results.add(value);
                    }
                    else
                    {
                        // Split value if it contains the list delimiter
                        Iterator<?> it = PropertyConverter.toIterator(value, getListDelimiter());
                        while (it.hasNext())
                        {
                            results.add(it.next());
                        }
                    }
                }

                if (!results.isEmpty())
                {
                    return (results.size() > 1) ? results : results.get(0);
                }
                else
                {
                    return null;
                }
            }
        };

        return op.execute();
    }