    public int getNumberOfBytes() {
        return Double.valueOf(Math.ceil(numberOfBits / (double) Byte.SIZE )).intValue();
    }