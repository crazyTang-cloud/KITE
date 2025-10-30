    private File writeTestFile(String content) throws IOException
    {
        File file = folder.newFile();
        PrintWriter out = new PrintWriter(new FileWriter(file));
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