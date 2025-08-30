            public double value(double x) {
                final double diff = x - mean;
                final double g = Gaussian.this.value(x);

                if (g == 0) {
                    // Avoid returning NaN in case of overflow.
                    return 0;
                } else {
                    return -2 * diff * i2s2 * g;
                }
            }