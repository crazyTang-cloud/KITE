    public String getHeader()
    {
        beginRead();
        try
        {
            return getLayout().getHeaderComment();
        }
        finally
        {
            endRead();
        }
    }