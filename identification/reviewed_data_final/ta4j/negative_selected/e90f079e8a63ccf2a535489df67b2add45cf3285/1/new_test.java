    public void testPowOverflowExponent() {
        Num x = PrecisionNum.valueOf("2");
        Num n = PrecisionNum.valueOf(superPrecisionLargeString);
        assertNumEquals("1", x.pow(n));
    }