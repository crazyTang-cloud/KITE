	public static void getSemanticPropsDualFromString(DualInputSemanticProperties target, String[] constantSetFirst, String[] constantSetSecond, String[] constantSetFirstExcept,
							String[] constantSetSecondExcept, String[] readFieldsFirst, String[] readFieldsSecond, TypeInformation<?> inType1, TypeInformation<?> inType2, TypeInformation<?> outType)
	{
		parseConstantFieldsFirst(constantSetFirst, target, inType1, outType);
		parseConstantFieldsSecond(constantSetSecond, target, inType2, outType);
		parseConstantFieldsFirstExcept(constantSetFirstExcept, target, inType1, outType);
		parseConstantFieldsSecondExcept(constantSetSecondExcept, target, inType2, outType);
		parseReadFieldsFirst(readFieldsFirst, target, inType1, outType);
		parseReadFieldsSecond(readFieldsSecond, target, inType2, outType);
	}