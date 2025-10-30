    public String toString() {
        try {

            Set<String> fieldNames = getFieldNames(this.getClass());

            StringBuilder buf = new StringBuilder();
            buf.append("<dubbo:");
            buf.append(getTagName(getClass()));
            Method[] methods = getClass().getMethods();
            for (Method method : methods) {
                try {
                    if (MethodUtils.isGetter(method)) {
                        String name = method.getName();
                        String key = calculateAttributeFromGetter(name);

                        // Fixes #4992, endless recursive call when NetUtils method fails.
                        if (!fieldNames.contains(key)) {
                            continue;
                        }

                        // filter non attribute
                        Parameter parameter = method.getAnnotation(Parameter.class);
                        if (parameter != null && !parameter.attribute()) {
                            continue;
                        }

                        Object value = method.invoke(this);
                        if (value != null) {
                            buf.append(' ');
                            buf.append(key);
                            buf.append("=\"");
                            buf.append(key.equals("password") ? "******" : value);
                            buf.append('\"');
                        }
                    }
                } catch (Exception e) {
                    logger.warn(e.getMessage(), e);
                }
            }
            buf.append(" />");
            return buf.toString();
        } catch (Throwable t) {
            logger.warn(t.getMessage(), t);
            return super.toString();
        }
    }