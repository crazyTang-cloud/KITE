    public synchronized PropertiesConfigurationLayout getLayout()
    {
        if (layout == null)
        {
            setLayout(createLayout());
        }
        return layout;
    }