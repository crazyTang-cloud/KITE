    public void equalsTest() {

        assertEquals(shape, shape);
        assertEquals(shape, new Shape(testFunction, 5, 1.0 / 10));
        assertNotEquals(shape, null);
        assertNotEquals(shape, new Shape(testFunction, 5, 1.0 / 11));
        assertNotEquals(shape, new Shape(testFunction, 4, 1.0 / 10));
        // Number of bits does not change equality,
        // only the number of bits and the number of hash functions
        final int numberOfBits = 10000;
        final int numberOfItems = 15;
        final int numberOfHashFunctions = 4;
        assertEquals(new Shape(testFunction, numberOfItems, numberOfBits, numberOfHashFunctions),
                     new Shape(testFunction, numberOfItems + 1, numberOfBits, numberOfHashFunctions));
        assertNotEquals(new Shape(testFunction, numberOfItems, numberOfBits, numberOfHashFunctions),
                        new Shape(testFunction, numberOfItems, numberOfBits + 1, numberOfHashFunctions));
        assertNotEquals(new Shape(testFunction, numberOfItems, numberOfBits, numberOfHashFunctions),
                        new Shape(testFunction, numberOfItems, numberOfBits, numberOfHashFunctions + 1));

        final HashFunctionIdentity testFunction2 = new HashFunctionIdentity() {

            @Override
            public String getName() {
                return "Test Function2";
            }

            @Override
            public ProcessType getProcessType() {
                return ProcessType.CYCLIC;
            }

            @Override
            public String getProvider() {
                return "Apache Commons Collection Tests";
            }

            @Override
            public long getSignature() {
                return 0;
            }

            @Override
            public Signedness getSignedness() {
                return Signedness.SIGNED;
            }
        };

        assertNotEquals(shape, new Shape(testFunction2, 4, 1.0 / 10));
    }