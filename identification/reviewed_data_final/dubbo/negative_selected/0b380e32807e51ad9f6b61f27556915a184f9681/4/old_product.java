    public void setEnvironment(String environment) {
        checkName(Constants.ENVIRONMENT, environment);
        if (environment != null) {
            if (!(Constants.DEVELOPMENT_ENVIRONMENT.equals(environment)
                    || Constants.TEST_ENVIRONMENT.equals(environment)
                    || Constants.PRODUCTION_ENVIRONMENT.equals(environment))) {

                throw new IllegalStateException(String.format("Unsupported environment: %s, only support %s/%s/%s, default is %s.",
                        environment,
                        Constants.DEVELOPMENT_ENVIRONMENT,
                        Constants.TEST_ENVIRONMENT,
                        Constants.PRODUCTION_ENVIRONMENT,
                        Constants.PRODUCTION_ENVIRONMENT));
            }
        }
        this.environment = environment;
    }