    public void testParseNullParseListener() throws Exception
    {
        FastqReader reader = createFastqReader();
        final String input = "";
        try
        {
            reader.parse(new InputSupplier<StringReader>()
                         {
                             @Override
                             public StringReader getInput() throws IOException {
                                 return new StringReader(input);
                             }
                         }, null);
            fail("parse(, null) expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
    }