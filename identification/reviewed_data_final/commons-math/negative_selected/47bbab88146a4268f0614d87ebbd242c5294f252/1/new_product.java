    public Complex[] inverseTransform(Complex[] f) {
        roots.computeOmega(-f.length);    // pass negative argument
        final double s = 1.0 / (unitary ? FastMath.sqrt(f.length) : f.length);
        return TransformUtils.scaleArray(fft(f), s);
    }