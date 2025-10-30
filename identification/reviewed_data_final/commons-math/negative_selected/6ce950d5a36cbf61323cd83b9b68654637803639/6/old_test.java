    public void testRoundDown() {
        double x = 0x1.fffffffffffffp-2; // greatest floating point value less than 0.5
        assertTrue(x < 0.5d);
        assertEquals(0, AccurateMath.round(x));

        x = 4503599627370497.0; // x = Math.pow(2, 52) + 1;
        assertEquals("4503599627370497", new BigDecimal(x).toString());
        assertTrue(x == Math.rint(x));
        assertTrue(x == AccurateMath.round(x));
        //assertTrue(x == Math.round(x)); // fails with Java 7, fixed in Java 8
    }