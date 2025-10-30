    public double getOffset(final Coordinates3D direction) {
        return Coordinates3D.angle(pole, direction) - 0.5 * FastMath.PI;
    }