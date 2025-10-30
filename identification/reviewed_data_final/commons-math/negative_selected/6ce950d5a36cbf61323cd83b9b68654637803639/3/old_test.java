    public void testFloorDivModInt() {
        UniformRandomProvider generator = RandomSource.create(RandomSource.WELL_1024_A,
                                                              0x7ccab45edeaab90al);
        for (int i = 0; i < 10000; ++i) {
            int a = generator.nextInt();
            int b = generator.nextInt();
            if (b == 0) {
                try {
                    AccurateMath.floorDiv(a, b);
                    fail("an exception should have been thrown");
                } catch (MathArithmeticException mae) {
                    // expected
                }
            } else {
                int d = AccurateMath.floorDiv(a, b);
                int m = AccurateMath.floorMod(a, b);
                assertEquals(AccurateMath.toIntExact(poorManFloorDiv(a, b)), d);
                assertEquals(AccurateMath.toIntExact(poorManFloorMod(a, b)), m);
                assertEquals(a, d * b + m);
                if (b < 0) {
                    assertTrue(m <= 0);
                    assertTrue(-m < -b);
                } else {
                    assertTrue(m >= 0);
                    assertTrue(m < b);
                }
            }
        }
    }