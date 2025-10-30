    public Set getAllowedMethods(final HttpResponse response) {
        if (response == null) {
            throw new IllegalArgumentException("HTTP response may not be null");
        }
        
        HeaderIterator it = response.headerIterator("Allow");
        Set methods = new HashSet();
        while (it.hasNext()) {
            Header header = it.nextHeader();
            HeaderElement[] elements = header.getElements();
            for (int i = 0; i < elements.length; i++) {
                methods.add(elements[i].getName());
            }
        }
        return methods;
    }