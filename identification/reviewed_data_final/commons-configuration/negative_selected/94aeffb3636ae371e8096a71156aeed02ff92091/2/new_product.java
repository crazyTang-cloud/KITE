    public void setPublicID(String publicID)
    {
        beginWrite();
        try
        {
            this.publicID = publicID;
        }
        finally
        {
            endWrite();
        }
    }