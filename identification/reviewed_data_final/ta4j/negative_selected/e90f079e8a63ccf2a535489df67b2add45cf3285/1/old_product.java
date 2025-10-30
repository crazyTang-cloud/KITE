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

        log.trace("n {}", n);
        int nDelegatePrecision = ((PrecisionNum) n).delegate.precision();
        log.trace("nDelegatePrecision {}", nDelegatePrecision);
        int nMathContextPrecision = ((PrecisionNum) n).mathContext.getPrecision();
        log.trace("nMathContextPrecision {}", nMathContextPrecision);
        int delegatePrecision = delegate.precision();
        log.trace("delegatePrecision {}", delegatePrecision);
        int mathContextPrecision = mathContext.getPrecision();
        log.trace("mathContextPrecision {}", mathContextPrecision);
        int precision = mathContext.getPrecision();
        log.trace("precision {}", precision);
        // get n = a+b, same precision as n
        BigDecimal aplusb = (((PrecisionNum) n).delegate);
        log.trace("aplusb {}", aplusb);
        // get the remainder 0 <= b < 1, looses precision as double
        BigDecimal b = aplusb.remainder(BigDecimal.ONE);
        log.trace("b {}", b);
        // bDouble looses precision
        double bDouble = b.doubleValue();
        log.trace("bDouble {}", bDouble);
        // get the whole number a
        BigDecimal a = aplusb.subtract(b);
        log.trace("a {}", a);
        // convert a to an int, fails on overflow
        int aInt = a.intValueExact();
        log.trace("aInt {}", aInt);
        // use BigDecimal pow(int)
        BigDecimal xpowa = delegate.pow(aInt);
        log.trace("xpowa {}", xpowa);
        // use double pow(double, double)
        double xpowb = Math.pow(delegate.doubleValue(), bDouble);
        log.trace("xpowb {}", xpowb);
        // use PrecisionNum.multiply(PrecisionNum)
        BigDecimal result = xpowa.multiply(new BigDecimal(xpowb));
        log.trace("result {}", result);
        return new PrecisionNum(result.toString());
    }