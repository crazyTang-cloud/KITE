    public Vector2D intersection(final Hyperplane<Euclidean2D> other) {
        final Line otherL = (Line) other;
        final double d = sin * otherL.cos - otherL.sin * cos;
        if (FastMath.abs(d) < 1.0e-10) {
            return null;
        }
        return new Vector2D((cos * otherL.originOffset - otherL.cos * originOffset) / d,
                           (sin * otherL.originOffset - otherL.sin * originOffset) / d);
    }