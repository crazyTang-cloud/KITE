    public SubnodeConfiguration getSection(String name)
    {
        if (name == null)
        {
            return getGlobalSection();
        }

        else
        {
            try
            {
                return configurationAt(name);
            }
            catch (IllegalArgumentException iex)
            {
                // the passed in key does not map to exactly one node
                // obtain the node for the section, create it on demand
                // (creation of a SubnodeConfiguration has to be synchronized)
                beginWrite(false);
                try
                {
                    return createAndInitializeSubnodeConfiguration(
                            getSectionNode(name), null, false);
                }
                finally
                {
                    endWrite();
                }
            }
        }
    }