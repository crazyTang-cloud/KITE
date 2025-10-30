    public void setFooter(String footer)
    {
        beginWrite();
        try
        {
            getLayout().setFooterComment(footer);
        }
        finally
        {
            endWrite();
        }
    }