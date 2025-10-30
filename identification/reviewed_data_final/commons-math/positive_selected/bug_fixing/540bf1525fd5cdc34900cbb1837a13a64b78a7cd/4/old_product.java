    public double getOffset(final Point point) {
        final Point2D p2D = (Point2D) point;
        return sin * p2D.x - cos * p2D.y + originOffset;
    }