    public FieldVector3D<T> subtract(final double factor, final Cartesian3D v) {
        return new FieldVector3D<>(x.subtract(factor * v.getX()),
                                    y.subtract(factor * v.getY()),
                                    z.subtract(factor * v.getZ()));
    }