	public static DualInputSemanticProperties getSemanticPropsDualFromString(String[] constantSetFirst, String[] constantSetSecond, String[] constantSetFirstExcept,
							String[] constantSetSecondExcept, String[] readFieldsFirst, String[] readFieldsSecond, TypeInformation<?> inType1, TypeInformation<?> inType2, TypeInformation<?> outType) {
		DualInputSemanticProperties result = new DualInputSemanticProperties();
		parseConstantFieldsFirst(constantSetFirst, result, inType1, outType);
		parseConstantFieldsSecond(constantSetSecond, result, inType2, outType);
		parseConstantFieldsFirstExcept(constantSetFirstExcept, result, inType1, outType);
		parseConstantFieldsSecondExcept(constantSetSecondExcept, result, inType2, outType);
		parseReadFieldsFirst(readFieldsFirst, result, inType1, outType);
		parseReadFieldsSecond(readFieldsSecond, result, inType2, outType);
		return result;
	}