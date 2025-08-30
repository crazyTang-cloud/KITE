    public boolean contains(final Point2D p) {
        return FastMath.abs(getOffset(p)) < 1.0e-10;
    }