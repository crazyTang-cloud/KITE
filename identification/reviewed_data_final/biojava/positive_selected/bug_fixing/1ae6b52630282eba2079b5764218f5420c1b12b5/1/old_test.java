        void selectMultipleElementsWithXPathSearchesWholeTree()
                throws  XPathExpressionException {
            Element a1  = (Element) doc.getElementsByTagName("a").item(0);
            
            ArrayList<Element> selected = XMLHelper.selectElements(a1, "/root");
            assertEquals(1, selected.size());
            assertEquals("root", selected.get(0).getTagName());
        }