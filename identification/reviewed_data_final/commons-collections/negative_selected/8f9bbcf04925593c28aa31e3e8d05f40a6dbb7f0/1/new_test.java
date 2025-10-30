    public void testTransformedBuffer_decorateTransform() {
        final Buffer originalBuffer = new ArrayStack();
        final Object[] els = new Object[] {"1", "3", "5", "7", "2", "4", "6"};
        for (final Object el : els) {
            originalBuffer.add(el);
        }
        final Buffer<?> buffer = TransformedBuffer.transformedBuffer(originalBuffer, TransformedCollectionTest.STRING_TO_INTEGER_TRANSFORMER);
        assertEquals(els.length, buffer.size());
        for (final Object el : els) {
            assertEquals(true, buffer.contains(new Integer((String) el)));
            assertEquals(false, buffer.contains(el));
        }
        
        assertEquals(false, buffer.remove(els[0]));
        assertEquals(true, buffer.remove(new Integer((String) els[0])));
    }