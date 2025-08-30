    public Point toSubSpace(final Point point) {
        final Point2D p2D = (Point2D) point;
        return new Point1D(cos * p2D.x + sin * p2D.y);
    }