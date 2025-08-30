        static ReadLevel combine(ReadLevel readLevel1, ReadLevel readLevel2) {
            if (readLevel1.priority > readLevel2.priority) {
                return readLevel1;
            }
            return readLevel2;
        }