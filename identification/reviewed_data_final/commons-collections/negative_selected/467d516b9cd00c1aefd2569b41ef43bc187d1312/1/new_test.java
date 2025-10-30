    public void testSimple() {
        final PatriciaTrie<Integer, String> intTrie = new PatriciaTrie<Integer, String>(new IntegerKeyAnalyzer());
        Assert.assertTrue(intTrie.isEmpty());
        Assert.assertEquals(0, intTrie.size());

        intTrie.put(1, "One");
        Assert.assertFalse(intTrie.isEmpty());
        Assert.assertEquals(1, intTrie.size());

        Assert.assertEquals("One", intTrie.remove(1));
        Assert.assertNull(intTrie.remove(1));
        Assert.assertTrue(intTrie.isEmpty());
        Assert.assertEquals(0, intTrie.size());

        intTrie.put(1, "One");
        Assert.assertEquals("One", intTrie.get(1));
        Assert.assertEquals("One", intTrie.put(1, "NotOne"));
        Assert.assertEquals(1, intTrie.size());
        Assert.assertEquals("NotOne", intTrie.get(1));
        Assert.assertEquals("NotOne", intTrie.remove(1));
        Assert.assertNull(intTrie.put(1, "One"));
    }