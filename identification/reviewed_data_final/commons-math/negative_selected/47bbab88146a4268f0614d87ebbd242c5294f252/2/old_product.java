    public Complex[] transform(Complex[] f)
            throws MathIllegalArgumentException {

        // TODO Is this necessary?
        roots.computeOmega(f.length);
        if (unitary) {
            final double s = 1.0 / FastMath.sqrt(f.length);
            return TransformUtils.scaleArray(fft(f), s);
        }
        return fft(f);
    }