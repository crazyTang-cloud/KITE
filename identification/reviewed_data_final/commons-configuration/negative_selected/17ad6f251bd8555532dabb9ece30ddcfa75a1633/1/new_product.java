    public Set<String> getSections()
    {
        Set<String> sections = new LinkedHashSet<String>();
        boolean globalSection = false;
        boolean inSection = false;

        beginRead();
        try
        {
            for (ConfigurationNode node : getRootNode().getChildren())
            {
                if (isSectionNode(node))
                {
                    inSection = true;
                    sections.add(node.getName());
                }
                else
                {
                    if (!inSection && !globalSection)
                    {
                        globalSection = true;
                        sections.add(null);
                    }
                }
            }
        }
        finally
        {
            endRead();
        }

        return sections;
    }