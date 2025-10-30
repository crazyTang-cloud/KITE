    public void setHeader(String header)
    {
        beginWrite();
        try
        {
            getLayout().setHeaderComment(header);
        }
        finally
        {
            endWrite();
        }
    }