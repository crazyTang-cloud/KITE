    public Object createBean(BeanCreationContext bcc) throws Exception
    {
        Object result = createBeanInstance(bcc);
        initBeanInstance(result, bcc);
        return result;
    }