    public boolean equals(final Object o) {
        if (o instanceof Shape) {
            final Shape other = (Shape) o;
            return
                other.getNumberOfBits() == getNumberOfBits() &&
                other.getNumberOfHashFunctions() == getNumberOfHashFunctions() &&
                HashFunctionValidator.areEqual(getHashFunctionIdentity(),
                                               other.getHashFunctionIdentity());
        }
        return false;
    }