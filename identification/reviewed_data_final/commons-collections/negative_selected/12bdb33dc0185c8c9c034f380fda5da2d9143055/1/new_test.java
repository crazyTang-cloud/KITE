    public final void testNumberOfBitMaps() {
        assertEquals(0, BitMap.numberOfBitMaps(0), "Number of bits 0");
        for (int i = 1; i < 65; i++) {
            assertEquals(1, BitMap.numberOfBitMaps(i), String.format("Number of bits %d", i));
        }
        for (int i = 65; i < 129; i++) {
            assertEquals(2, BitMap.numberOfBitMaps(i), String.format("Number of bits %d", i));
        }
        assertEquals(3, BitMap.numberOfBitMaps(129), "Number of bits 129");
    }