    public void testPointAt() {
        Line l = new Line(new Point2D(2, 1), new Point2D(-2, -2));
        for (double a = -2.0; a < 2.0; a += 0.2) {
            Point1D pA = new Point1D(a);
            Point2D point = (Point2D) l.toSpace(pA);
            Assert.assertEquals(a, ((Point1D) l.toSubSpace(point)).getAbscissa(), 1.0e-10);
            Assert.assertEquals(0.0, l.getOffset(point),   1.0e-10);
            for (double o = -2.0; o < 2.0; o += 0.2) {
                point = l.getPointAt(pA, o);
                Assert.assertEquals(a, ((Point1D) l.toSubSpace(point)).getAbscissa(), 1.0e-10);
                Assert.assertEquals(o, l.getOffset(point),   1.0e-10);
            }
        }
    }