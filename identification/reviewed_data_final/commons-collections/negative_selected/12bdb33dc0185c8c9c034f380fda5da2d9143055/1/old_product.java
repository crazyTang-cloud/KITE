    public static int numberOfBitMaps(final int numberOfBits) {
        return ((numberOfBits - 1) >> DIVIDE_BY_64) + 1;
    }