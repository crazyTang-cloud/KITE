    public Num pow(Num n) {
        // There is no BigDecimal.pow(BigDecimal).  We could do:
        //   double Math.pow(double delegate.doubleValue(), double n)
        // But that could overflow any of the three doubles.
        // Instead perform:
        //   x^(a+b) = x^a * x^b
        // Where:
        //   n = a+b
        //   a is a whole number (make sure it doesn't overflow int)
        //   remainder 0 <= b < 1
        // So:
        //   x^a uses   PrecisionNum ((PrecisionNum) x).pow(int a)  cannot overflow Num
        //   x^b uses   double Math.pow(double x, double b)         cannot overflow double because b < 1.
        // As suggested: https://stackoverflow.com/a/3590314

        // get n = a+b, same precision as n
        BigDecimal aplusb = (((PrecisionNum) n).delegate);
        // get the remainder 0 <= b < 1, looses precision as double
        BigDecimal b = aplusb.remainder(BigDecimal.ONE);
        // bDouble looses precision
        double bDouble = b.doubleValue();
        // get the whole number a
        BigDecimal a = aplusb.subtract(b);
        // convert a to an int, fails on overflow
        int aInt = a.intValueExact();
        // use BigDecimal pow(int)
        BigDecimal xpowa = delegate.pow(aInt);
        // use double pow(double, double)
        double xpowb = Math.pow(delegate.doubleValue(), bDouble);
        // use PrecisionNum.multiply(PrecisionNum)
        BigDecimal result = xpowa.multiply(new BigDecimal(xpowb));
        return new PrecisionNum(result.toString());
    }