    public Complex[] transform(Complex[] f) {
        final double[][] dataRI = TransformUtils.createRealImaginaryArray(f);

        transformInPlace(dataRI, type, false);
        // if (unitary) {
        // final double s = 1.0 / FastMath.sqrt(f.length);
        // TransformUtils.scaleArray(dataRI[0], s);
        // TransformUtils.scaleArray(dataRI[1], s);
        // }

        return TransformUtils.createComplexArray(dataRI);
    }