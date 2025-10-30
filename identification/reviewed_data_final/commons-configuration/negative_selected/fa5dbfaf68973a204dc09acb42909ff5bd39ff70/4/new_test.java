    private File writeTestFile(final String content) throws IOException
    {
        final File file = folder.newFile();
        final PrintWriter out = new PrintWriter(new FileWriter(file));
        try
        {
            out.println(content);
        }
        finally
        {
            out.close();
        }
        return file;
    }