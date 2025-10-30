    public Double getPropeller(int bp) {
        if (bp < 0 || bp >= getPairingParameters().length) throw new IllegalArgumentException();
        return pairingParameters[bp][1];
    }