    public void testGetIterator() {
        final Object[] objArray = { "a", "b", "c" };
        final Map<String, String> inMap = new HashMap<>();
        final Node[] nodes = createNodes();
        final NodeList nodeList = createNodeList(nodes);

        assertTrue("returns empty iterator when null passed", IteratorUtils.getIterator(null) instanceof EmptyIterator);
        assertTrue("returns Iterator when Iterator directly ",
                IteratorUtils.getIterator(iterableA.iterator()) instanceof Iterator);
        assertTrue("returns Iterator when iterable passed", IteratorUtils.getIterator(iterableA) instanceof Iterator);
        assertTrue("returns ObjectArrayIterator when Object array passed",
                IteratorUtils.getIterator(objArray) instanceof ObjectArrayIterator);
        assertTrue("returns Iterator when Map passed", IteratorUtils.getIterator(inMap) instanceof Iterator);
        assertTrue("returns NodeListIterator when nodeList passed",
                IteratorUtils.getIterator(nodeList) instanceof NodeListIterator);
        assertTrue("returns EnumerationIterator when Enumeration passed",
                IteratorUtils.getIterator(new Vector().elements()) instanceof EnumerationIterator);
        final Node node1 = createMock(Node.class);
        assertTrue("returns NodeListIterator when nodeList passed",
                IteratorUtils.getIterator(node1) instanceof NodeListIterator);
        final Dictionary dic = createMock(Dictionary.class);
        assertTrue("returns EnumerationIterator when Dictionary passed",
                IteratorUtils.getIterator(dic) instanceof EnumerationIterator);
        final int[] arr = new int[8];
        assertTrue("returns ArrayIterator when array passed", IteratorUtils.getIterator(arr) instanceof ArrayIterator);
    }