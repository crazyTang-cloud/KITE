    public <T> T getExtension(Class<T> type, String name) {

        //SPI should be get from SpiExtensionFactory
        if (type.isInterface() && type.isAnnotationPresent(SPI.class)) {
            return null;
        }

        for (ApplicationContext context : CONTEXTS) {
//            if (context.containsBean(name)) {
//                Object bean = context.getBean(name);
//                if (type.isInstance(bean)) {
//                    return (T) bean;
//                }
//            }
            T bean = BeanFactoryUtils.getOptionalBean(context, name, type);
            if (bean != null) {
                return bean;
            }
        }

        logger.warn("No spring extension (bean) named:" + name + ", try to find an extension (bean) of type " + type.getName());

        if (Object.class == type) {
            return null;
        }

//        for (ApplicationContext context : CONTEXTS) {
//            try {
//                return context.getBean(type);
//            } catch (NoUniqueBeanDefinitionException multiBeanExe) {
//                logger.warn("Find more than 1 spring extensions (beans) of type " + type.getName() + ", will stop auto injection. Please make sure you have specified the concrete parameter type and there's only one extension of that type.");
//            } catch (NoSuchBeanDefinitionException noBeanExe) {
//                if (logger.isDebugEnabled()) {
//                    logger.debug("Error when get spring extension(bean) for type:" + type.getName(), noBeanExe);
//                }
//            }
//        }
//
//        logger.warn("No spring extension (bean) named:" + name + ", type:" + type.getName() + " found, stop get bean.");

        return null;
    }