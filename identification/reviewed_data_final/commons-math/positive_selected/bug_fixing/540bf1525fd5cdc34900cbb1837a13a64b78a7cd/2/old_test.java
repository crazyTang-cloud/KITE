    public void testIntersection() {
        Line    l1 = new Line(new Point2D( 0, 1), new Point2D(1, 2));
        Line    l2 = new Line(new Point2D(-1, 2), new Point2D(2, 1));
        Point2D p  = (Point2D) l1.intersection(l2);
        Assert.assertEquals(0.5, p.x, 1.0e-10);
        Assert.assertEquals(1.5, p.y, 1.0e-10);
    }