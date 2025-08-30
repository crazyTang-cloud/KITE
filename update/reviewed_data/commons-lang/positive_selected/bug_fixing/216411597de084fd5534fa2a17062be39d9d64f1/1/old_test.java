    public void testBoolsToHexDigitM0_4bits_2args() {
        // boolean[] shortArray = new boolean[]{true,true,false};
        // assertEquals('6', Conversion.boolsToHexDigitM0(shortArray,0));
        // assertEquals('3', Conversion.boolsToHexDigitM0(shortArray,1));
        // assertEquals('1', Conversion.boolsToHexDigitM0(shortArray,2));
        boolean[] shortArray = new boolean[]{true, true, false, true};
        assertEquals('D', Conversion.boolsToHexDigitM0_4bits(shortArray, 0));
        boolean[] longArray = new boolean[]{true, false, true, false, false, true, true};
        assertEquals('A', Conversion.boolsToHexDigitM0_4bits(longArray, 0));
        assertEquals('4', Conversion.boolsToHexDigitM0_4bits(longArray, 1));
        assertEquals('9', Conversion.boolsToHexDigitM0_4bits(longArray, 2));
        assertEquals('3', Conversion.boolsToHexDigitM0_4bits(longArray, 3));
        // assertEquals('6', Conversion.boolsToHexDigitM0(longArray,4));
        // assertEquals('3', Conversion.boolsToHexDigitM0(longArray,5));
        // assertEquals('1', Conversion.boolsToHexDigitM0(longArray,6));
        boolean[] maxLengthArray = new boolean[]{
            true, false, true, false, false, true, true, true};
        assertEquals('A', Conversion.boolsToHexDigitM0_4bits(maxLengthArray, 0));
        assertEquals('4', Conversion.boolsToHexDigitM0_4bits(maxLengthArray, 1));
        assertEquals('9', Conversion.boolsToHexDigitM0_4bits(maxLengthArray, 2));
        assertEquals('3', Conversion.boolsToHexDigitM0_4bits(maxLengthArray, 3));
        assertEquals('7', Conversion.boolsToHexDigitM0_4bits(maxLengthArray, 4));
        // assertEquals('7', Conversion.boolsToHexDigitM0(longArray,5));
        // assertEquals('3', Conversion.boolsToHexDigitM0(longArray,6));
        // assertEquals('1', Conversion.boolsToHexDigitM0(longArray,7));
        boolean[] javaDocCheck = new boolean[]{
            true, false, false, true, true, false, true, false};
        assertEquals('D', Conversion.boolsToHexDigitM0_4bits(javaDocCheck, 3));

    }