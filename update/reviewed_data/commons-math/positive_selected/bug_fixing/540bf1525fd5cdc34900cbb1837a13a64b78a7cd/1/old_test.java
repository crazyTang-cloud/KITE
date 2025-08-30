    public void testContains() {
        Line l = new Line(new Point2D(0, 1), new Point2D(1, 2));
        Assert.assertTrue(l.contains(new Point2D(0, 1)));
        Assert.assertTrue(l.contains(new Point2D(1, 2)));
        Assert.assertTrue(l.contains(new Point2D(7, 8)));
        Assert.assertTrue(! l.contains(new Point2D(8, 7)));
    }