    public void load(final PropertiesConfiguration config, final Reader in)
            throws ConfigurationException
    {
        loadCounter.incrementAndGet();
        final PropertiesConfiguration.PropertiesReader reader =
                config.getIOFactory().createPropertiesReader(in);

        try
        {
            while (reader.nextProperty())
            {
                if (config.propertyLoaded(reader.getPropertyName(),
                        reader.getPropertyValue(), seenStack))
                {
                    final boolean contained = layoutData.containsKey(reader
                            .getPropertyName());
                    int blankLines = 0;
                    int idx = checkHeaderComment(reader.getCommentLines());
                    while (idx < reader.getCommentLines().size()
                            && reader.getCommentLines().get(idx).length() < 1)
                    {
                        idx++;
                        blankLines++;
                    }
                    final String comment = extractComment(reader.getCommentLines(),
                            idx, reader.getCommentLines().size() - 1);
                    final PropertyLayoutData data = fetchLayoutData(reader
                            .getPropertyName());
                    if (contained)
                    {
                        data.addComment(comment);
                        data.setSingleLine(false);
                    }
                    else
                    {
                        data.setComment(comment);
                        final int blankLines1 = blankLines;
                        data.setBlankLines(blankLines1);
                        data.setSeparator(reader.getPropertySeparator());
                    }
                }
            }

            setFooterComment(extractComment(reader.getCommentLines(), 0, reader
                    .getCommentLines().size() - 1));
        }
        catch (final IOException ioex)
        {
            throw new ConfigurationException(ioex);
        }
        finally
        {
            loadCounter.decrementAndGet();
        }
    }