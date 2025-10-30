    public boolean equals(final Object o) {
        if (o instanceof Shape) {
            final Shape other = (Shape) o;
            return
                getNumberOfBits() == other.getNumberOfBits() &&
                getNumberOfHashFunctions() == other.getNumberOfHashFunctions() &&
                HashFunctionValidator.areEqual(getHashFunctionIdentity(),
                                               other.getHashFunctionIdentity());
        }
        return false;
    }