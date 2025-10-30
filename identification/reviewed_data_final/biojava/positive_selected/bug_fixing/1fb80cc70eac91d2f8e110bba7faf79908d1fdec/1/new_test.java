    public void testGetSetInsCode() {
//        System.out.println("getInsCode");
        ResidueNumber instance = new ResidueNumber("A", 42, ' ');
        Character expResult = ' ';
        Character result = instance.getInsCode();
        assertEquals(expResult, result);
    }