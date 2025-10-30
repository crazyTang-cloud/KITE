    public void clear()
    {
        fireEvent(EVENT_CLEAR, null, null, true);
        configurations = new ArrayList<ConfigData>();
        namedConfigurations = new HashMap<String, Configuration>();
        fireEvent(EVENT_CLEAR, null, null, false);
        invalidate();
    }