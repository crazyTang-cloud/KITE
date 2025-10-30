    public Configuration getInMemoryConfiguration()
    {
        beginRead();
        try
        {
            return inMemoryConfiguration;
        }
        finally
        {
            endRead();
        }
    }