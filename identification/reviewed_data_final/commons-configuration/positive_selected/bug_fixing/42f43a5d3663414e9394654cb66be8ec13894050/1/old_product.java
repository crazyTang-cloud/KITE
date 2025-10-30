    public void setURL(URL url)
    {
        synchronized (fileSpec)
        {
            initFileSpecWithURL(fileSpec, url);
        }
        fireLocationChangedEvent();
    }