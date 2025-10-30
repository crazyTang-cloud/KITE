    protected Complex[] fft(Complex[] data)
            throws MathIllegalArgumentException {

        if (!ArithmeticUtils.isPowerOfTwo(data.length)) {
            throw new MathIllegalArgumentException(
                    LocalizedFormats.NOT_POWER_OF_TWO_CONSIDER_PADDING,
                    Integer.valueOf(data.length));
        }

        final int n = data.length;
        final Complex[] f = new Complex[n];

        // initial simple cases
        if (n == 1) {
            f[0] = data[0];
            return f;
        }
        if (n == 2) {
            f[0] = data[0].add(data[1]);
            f[1] = data[0].subtract(data[1]);
            return f;
        }

        // permute original data array in bit-reversal order
        int ii = 0;
        for (int i = 0; i < n; i++) {
            f[i] = data[ii];
            int k = n >> 1;
            while (ii >= k && k > 0) {
                ii -= k; k >>= 1;
            }
            ii += k;
        }

        // the bottom base-4 round
        for (int i = 0; i < n; i += 4) {
            final Complex a = f[i].add(f[i + 1]);
            final Complex b = f[i + 2].add(f[i + 3]);
            final Complex c = f[i].subtract(f[i + 1]);
            final Complex d = f[i + 2].subtract(f[i + 3]);
            final Complex e1 = c.add(d.multiply(Complex.I));
            final Complex e2 = c.subtract(d.multiply(Complex.I));
            f[i] = a.add(b);
            f[i + 2] = a.subtract(b);
            // omegaCount indicates forward or inverse transform
            f[i + 1] = roots.isForward() ? e2 : e1;
            f[i + 3] = roots.isForward() ? e1 : e2;
        }

        // iterations from bottom to top take O(N*logN) time
        for (int i = 4; i < n; i <<= 1) {
            final int m = n / (i << 1);
            for (int j = 0; j < n; j += i << 1) {
                for (int k = 0; k < i; k++) {
                    //z = f[i+j+k].multiply(roots.getOmega(k*m));
                    final int km = k * m;
                    final double omegaKmReal = roots.getOmegaReal(km);
                    final double omegaKmImag = roots.getOmegaImaginary(km);
                    //z = f[i+j+k].multiply(omega[k*m]);
                    final Complex z = new Complex(
                        f[i + j + k].getReal() * omegaKmReal -
                        f[i + j + k].getImaginary() * omegaKmImag,
                        f[i + j + k].getReal() * omegaKmImag +
                        f[i + j + k].getImaginary() * omegaKmReal);

                    f[i + j + k] = f[j + k].subtract(z);
                    f[j + k] = f[j + k].add(z);
                }
            }
        }
        return f;
    }