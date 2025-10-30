    public void testClear()
    {
        try
        {
            config.clear();
            fail("Could remove properties!");
        }
        catch (UnsupportedOperationException uoex)
        {
            // ok
        }
    }