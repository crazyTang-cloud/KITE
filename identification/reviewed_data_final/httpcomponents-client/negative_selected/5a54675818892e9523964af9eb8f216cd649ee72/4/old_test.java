    public void testMalformedDateHeaderIsIgnored() {

        Header[] headers = new Header[] { new BasicHeader("Date", "asdf") };
        CacheEntry entry = getEntry(headers);

        Date d = entry.getDateValue();

        Assert.assertNull(d);
    }