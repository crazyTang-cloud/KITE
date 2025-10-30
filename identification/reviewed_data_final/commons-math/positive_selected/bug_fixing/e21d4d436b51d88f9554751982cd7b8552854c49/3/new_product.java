    public double getOffset(final Cartesian3D direction) {
        return Cartesian3D.angle(pole, direction) - 0.5 * FastMath.PI;
    }