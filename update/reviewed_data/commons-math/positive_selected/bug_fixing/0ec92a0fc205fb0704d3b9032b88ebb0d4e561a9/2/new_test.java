    public void testNextAfterSpecialCases() {
        assertTrue(Double.isInfinite(FastMath.nextAfter(Double.NEGATIVE_INFINITY, 0)));
        assertTrue(Double.isInfinite(FastMath.nextAfter(Double.POSITIVE_INFINITY, 0)));
        assertTrue(Double.isNaN(FastMath.nextAfter(Double.NaN, 0)));
        assertTrue(Double.isInfinite(FastMath.nextAfter(Double.MAX_VALUE, Double.POSITIVE_INFINITY)));
        assertTrue(Double.isInfinite(FastMath.nextAfter(-Double.MAX_VALUE, Double.NEGATIVE_INFINITY)));
        assertEquals(Double.MIN_VALUE, FastMath.nextAfter(0, 1), 0);
        assertEquals(-Double.MIN_VALUE, FastMath.nextAfter(0, -1), 0);
        assertEquals(0, FastMath.nextAfter(Double.MIN_VALUE, -1), 0);
        assertEquals(0, FastMath.nextAfter(-Double.MIN_VALUE, 1), 0);
    }