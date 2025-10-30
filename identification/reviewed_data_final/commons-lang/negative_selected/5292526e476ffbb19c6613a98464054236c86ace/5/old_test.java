    public void testCreateNumberMagnitude() {
        // Test Float.MAX_VALUE, and same with +1 in final digit to check conversion changes to next Number type
        assertEquals(Float.class,  NumberUtils.createNumber("3.4028235e+38").getClass());
        assertEquals(Double.class, NumberUtils.createNumber("3.4028236e+38").getClass());

        // Test Double.MAX_VALUE
        assertEquals(Double.class,     NumberUtils.createNumber("1.7976931348623157e+308").getClass());
        // Test with +2 in final digit (+1 does not cause roll-over to BigDecimal)
        assertEquals(BigDecimal.class, NumberUtils.createNumber("1.7976931348623159e+308").getClass());
        
        assertEquals(Integer.class, NumberUtils.createNumber("0x12345678").getClass());
        assertEquals(Long.class,    NumberUtils.createNumber("0x123456789").getClass());

        assertEquals(Long.class,       NumberUtils.createNumber("0x7fffffffffffffff").getClass());
        assertEquals(BigInteger.class, NumberUtils.createNumber("0x7fffffffffffffff0").getClass());

        assertEquals(Long.class,       NumberUtils.createNumber("#7fffffffffffffff").getClass());
        assertEquals(BigInteger.class, NumberUtils.createNumber("#7fffffffffffffff0").getClass());

        assertEquals(Integer.class, NumberUtils.createNumber("017777777777").getClass()); // 31 bits
        assertEquals(Long.class,    NumberUtils.createNumber("037777777777").getClass()); // 32 bits

        assertEquals(Long.class,       NumberUtils.createNumber("0777777777777777777777").getClass()); // 63 bits
        assertEquals(BigInteger.class, NumberUtils.createNumber("01777777777777777777777").getClass());// 64 bits
    }