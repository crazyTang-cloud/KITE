  public Vector3D getAxis(final RotationConvention convention) {
    final double squaredSine = q1 * q1 + q2 * q2 + q3 * q3;
    if (squaredSine == 0) {
      return convention == RotationConvention.VECTOR_OPERATOR ? Vector3D.PLUS_I : Vector3D.MINUS_I;
    } else {
        final double sgn = convention == RotationConvention.VECTOR_OPERATOR ? +1 : -1;
        if (q0 < 0) {
            final double inverse = sgn / FastMath.sqrt(squaredSine);
            return new Vector3D(q1 * inverse, q2 * inverse, q3 * inverse);
        }
        final double inverse = -sgn / FastMath.sqrt(squaredSine);
        return new Vector3D(q1 * inverse, q2 * inverse, q3 * inverse);
    }
  }