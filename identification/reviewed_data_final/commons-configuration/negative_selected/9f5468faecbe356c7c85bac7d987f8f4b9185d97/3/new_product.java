    public Configuration getConfiguration(int index)
    {
        beginRead();
        try
        {
            return configList.get(index);
        }
        finally
        {
            endRead();
        }
    }