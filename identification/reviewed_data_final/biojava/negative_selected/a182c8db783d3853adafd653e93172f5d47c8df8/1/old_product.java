    public Double getPropeller(int bp) {
        if (bp < 0 || bp >= getPairingParameters().length) throw new IllegalArgumentException("Base pair number is out of range.");
        return pairingParameters[bp][1];
    }