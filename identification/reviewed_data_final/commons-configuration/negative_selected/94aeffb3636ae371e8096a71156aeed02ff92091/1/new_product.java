    public void setSystemID(String systemID)
    {
        beginWrite();
        try
        {
            this.systemID = systemID;
        }
        finally
        {
            endWrite();
        }
    }