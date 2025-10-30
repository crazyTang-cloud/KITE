    public void testGetURIList() throws Exception
    {
        // missing list
        ListAssert.assertEquals(null, conf.getURIList("uri.list", null));

        List<Object> expected = new ArrayList<>();
        expected.add(new URI("http://jakarta.apache.org"));
        expected.add(new URI("http://www.apache.org"));

        // list of strings
        ListAssert.assertEquals(expected, conf.getURIList("uri.list1"));

        // list of strings, comma separated
        ListAssert.assertEquals(expected, conf.getURIList("uri.list2"));

        // list of URI objects
        ListAssert.assertEquals(expected, conf.getURIList("uri.list3"));

        // array of URI objects
        ListAssert.assertEquals(expected, conf.getURIList("uri.list4"));

        // list of URI objects
        ListAssert.assertEquals(expected, conf.getURIList("uri.list6"));

        // list of interpolated values
        ListAssert.assertEquals(expected, conf.getURIList("uri.list.interpolated"));

        // single URI values
        expected = new ArrayList<>();
        expected.add(new URI("http://jakarta.apache.org"));
        ListAssert.assertEquals(expected, conf.getURIList("uri.string"));
        ListAssert.assertEquals(expected, conf.getURIList("uri.object"));

        // empty list
        ListAssert.assertEquals(new ArrayList<>(), conf.getURIList("empty"));
    }