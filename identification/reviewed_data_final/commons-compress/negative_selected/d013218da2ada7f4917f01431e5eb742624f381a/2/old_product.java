    public void addAttribute(final NewAttribute attribute) {
        usedAtLeastOnce = true;
        final InputStream stream = new ByteArrayInputStream(attribute.getBytes());
        for (Object attributeLayoutElement : attributeLayoutElements) {
            final AttributeLayoutElement layoutElement = (AttributeLayoutElement) attributeLayoutElement;
            layoutElement.addAttributeToBand(attribute, stream);
        }
    }