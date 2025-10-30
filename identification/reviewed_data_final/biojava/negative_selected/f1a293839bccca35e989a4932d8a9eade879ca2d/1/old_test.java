        void delimiterCanBeAnyLength(){
            populateItems();
            assertEquals("a---b---c", StringManipulationHelper.join(items,"---"));
            
        }