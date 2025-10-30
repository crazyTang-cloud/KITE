    public void testEquals() {
//        System.out.println("equals");
        ResidueNumber number1 = new ResidueNumber("A", 42, ' ');
        ResidueNumber number2 = new ResidueNumber("A", 42, ' ');
        boolean expResult = true;
        boolean result = number2.equals(number1);
        assertEquals(expResult, result);

        Set<ResidueNumber> numberSet= new HashSet<ResidueNumber>();
        numberSet.add(number1);
        numberSet.add(number2);
        assertEquals(1, numberSet.size());

    }