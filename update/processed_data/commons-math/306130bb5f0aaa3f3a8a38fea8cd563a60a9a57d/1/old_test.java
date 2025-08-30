    public void testCombine() {
        BivariateRealFunction bi = new Add();
        UnivariateRealFunction id = new Identity();
        UnivariateRealFunction m = new Minus();
        UnivariateRealFunction c = FunctionUtils.combine(bi, id, m);
        Assert.assertEquals(0, c.value(2.3456), EPS);

        bi = new Multiply();
        UnivariateRealFunction inv = new Inverse();
        c = FunctionUtils.combine(bi, id, inv);
        Assert.assertEquals(1, c.value(2.3456), EPS);
    }