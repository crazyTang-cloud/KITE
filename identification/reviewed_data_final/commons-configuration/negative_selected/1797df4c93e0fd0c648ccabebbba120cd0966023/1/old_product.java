        public PropertiesWriter createPropertiesWriter(Writer out, ListDelimiterHandler handler)
        {
            return new JupPropertiesWriter(out, handler, escapeUnicode);
        }