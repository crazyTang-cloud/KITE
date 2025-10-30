    public Double getPropeller(int bp) {
        checkArgument(bp);
        return pairingParameters[bp][1];
    }