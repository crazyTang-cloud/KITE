    public void setURL(final URL url)
    {
        new Updater()
        {
            @Override
            protected void updateBuilder(FileLocatorBuilder builder)
            {
                builder.sourceURL(url);
                builder.basePath(null).fileName(null);
            }
        }.update();
    }