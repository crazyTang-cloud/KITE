    public void testGetSetInsCode() {
//        System.out.println("getInsCode");
        ResidueNumber instance = new ResidueNumber("A", 42, " ");
        String expResult = " ";
        String result = instance.getInsCode();
        assertEquals(expResult, result);
    }