    public FieldVector3D<T> add(final double factor, final Cartesian3D v) {
        return new FieldVector3D<>(x.add(factor * v.getX()),
                                    y.add(factor * v.getY()),
                                    z.add(factor * v.getZ()));
    }