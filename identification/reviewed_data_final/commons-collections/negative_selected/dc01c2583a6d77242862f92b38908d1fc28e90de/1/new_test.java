    public void testLooping1() throws Exception {
        final List<String> list = Arrays.asList("a");
        final LoopingIterator<String> loop = new LoopingIterator<>(list);

        assertTrue(loop.hasNext(), "1st hasNext should return true");
        assertEquals("a", loop.next());

        assertTrue(loop.hasNext(), "2nd hasNext should return true");
        assertEquals("a", loop.next());

        assertTrue(loop.hasNext(), "3rd hasNext should return true");
        assertEquals("a", loop.next());

    }