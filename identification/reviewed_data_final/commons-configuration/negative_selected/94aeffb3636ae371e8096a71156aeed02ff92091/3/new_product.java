    public String getSystemID()
    {
        beginRead();
        try
        {
            return systemID;
        }
        finally
        {
            endRead();
        }
    }