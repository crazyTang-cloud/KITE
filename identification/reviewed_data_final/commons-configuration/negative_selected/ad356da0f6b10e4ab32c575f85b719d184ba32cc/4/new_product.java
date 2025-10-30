    public String getFooter()
    {
        beginRead();
        try
        {
            return getLayout().getFooterComment();
        }
        finally
        {
            endRead();
        }
    }