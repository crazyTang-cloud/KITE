    public void testFloorModInt() {
        assertEquals(+1, AccurateMath.floorMod(+4, +3));
        assertEquals(+2, AccurateMath.floorMod(-4, +3));
        assertEquals(-2, AccurateMath.floorMod(+4, -3));
        assertEquals(-1, AccurateMath.floorMod(-4, -3));
        try {
            AccurateMath.floorMod(1, 0);
            fail("an exception should have been thrown");
        } catch (MathArithmeticException mae) {
            // expected
        }
        for (int a = -100; a <= 100; ++a) {
            for (int b = -100; b <= 100; ++b) {
                if (b != 0) {
                    assertEquals(poorManFloorMod(a, b), AccurateMath.floorMod(a, b));
                }
            }
        }
    }