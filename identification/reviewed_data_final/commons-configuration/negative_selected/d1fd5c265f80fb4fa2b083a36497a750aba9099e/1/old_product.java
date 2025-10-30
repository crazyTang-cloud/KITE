    public void clear()
    {
        fireEvent(EVENT_CLEAR, null, null, true);
        configurations = new ArrayList<ConfigData>();
        namedConfigurations = new HashMap<String, AbstractConfiguration>();
        fireEvent(EVENT_CLEAR, null, null, false);
        invalidate();
    }