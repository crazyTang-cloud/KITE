import javalang
from typing import Dict, Any

class JavaLangAnalyzer:
    def __init__(self):
        self.nodes = []
        self.package_name = None
        self.imports = []
        self.class_info = None

    def parse_content(self, content: str) -> Dict[str, Any]:
        """解析Java代码内容"""
        try:
            self.nodes = []
            self.package_name = None
            self.imports = []
            self.class_info = None

            tree = javalang.parse.parse(content)
            self._extract_from_ast(tree)
            return self._generate_summary()
        except Exception:
            return {'error': True}

    def _extract_from_ast(self, tree: javalang.tree.CompilationUnit):
        """从AST提取信息"""
        try:
            if tree.package:
                self.package_name = tree.package.name
        except Exception:
            pass

        try:
            for imp in tree.imports:
                self.imports.append(imp.path)
        except Exception:
            pass

        try:
            for type_decl in tree.types:
                self._extract_type_declaration(type_decl)
        except Exception:
            pass

    def _extract_type_declaration(self, type_decl):
        """提取类型声明（类、接口、枚举等）"""
        try:
            if isinstance(type_decl, javalang.tree.ClassDeclaration):
                node_type = "class"
            elif isinstance(type_decl, javalang.tree.InterfaceDeclaration):
                node_type = "interface"
            elif isinstance(type_decl, javalang.tree.EnumDeclaration):
                node_type = "enum"
            else:
                node_type = "class"

            modifiers = list(type_decl.modifiers) if type_decl.modifiers else []
            visibility = self._extract_visibility(modifiers)
            other_modifiers = [m for m in modifiers if m not in ['public', 'private', 'protected']]

            extends = []
            if hasattr(type_decl, 'extends') and type_decl.extends:
                if isinstance(type_decl.extends, list):
                    extends = [e.name for e in type_decl.extends if hasattr(e, "name")]
                else:
                    if hasattr(type_decl.extends, "name"):
                        extends = [type_decl.extends.name]
            implements = []
            if hasattr(type_decl, 'implements') and type_decl.implements:
                implements = [impl.name for impl in type_decl.implements if hasattr(impl, "name")]

            self.class_info = {
                'name': type_decl.name,
                'type': node_type,
                'visibility': visibility,
                'modifiers': other_modifiers,
                'extends': extends,
                'implements': implements
            }

            if hasattr(type_decl, 'body') and type_decl.body:
                self._extract_class_body(type_decl.body)
        except Exception:
            pass

    def _extract_class_body(self, body):
        """提取类体内容"""
        for member in body:
            try:
                if isinstance(member, javalang.tree.FieldDeclaration):
                    self._extract_field(member)
                elif isinstance(member, javalang.tree.MethodDeclaration):
                    self._extract_method(member)
                elif isinstance(member, javalang.tree.ConstructorDeclaration):
                    self._extract_constructor(member)
            except Exception:
                continue

    def _extract_field(self, field_decl):
        """提取字段"""
        try:
            for declarator in field_decl.declarators:
                modifiers = list(field_decl.modifiers) if field_decl.modifiers else []
                visibility = self._extract_visibility(modifiers)
                other_modifiers = [m for m in modifiers if m not in ['public', 'private', 'protected']]
                return_type = self._type_to_string(field_decl.type)
                signature = f"{visibility} {' '.join(other_modifiers)} {return_type} {declarator.name}"
                node = {
                    "type": "field",
                    "name": declarator.name,
                    "visibility": visibility,
                    "modifiers": other_modifiers,
                    "return_type": return_type,
                    "signature": signature
                }
                self.nodes.append(node)
        except Exception:
            pass

    def _extract_method(self, method_decl):
        """提取方法"""
        try:
            modifiers = list(method_decl.modifiers) if method_decl.modifiers else []
            visibility = self._extract_visibility(modifiers)
            other_modifiers = [m for m in modifiers if m not in ['public', 'private', 'protected']]
            parameters = [{"type": self._type_to_string(param.type), "name": param.name} for param in method_decl.parameters] if method_decl.parameters else []
            return_type = self._type_to_string(method_decl.return_type) if method_decl.return_type else 'void'
            # 推荐写法，兼容所有 Python 版本
            param_str = ", ".join([f"{p['type']} {p['name']}" for p in parameters])
            signature = f"{visibility} {' '.join(other_modifiers)} {return_type} {method_decl.name}({param_str})"

            node = {
                "type": "method",
                "name": method_decl.name,
                "visibility": visibility,
                "modifiers": other_modifiers,
                "return_type": return_type,
                "parameters": parameters,
                "signature": signature
            }
            self.nodes.append(node)
        except Exception:
            pass

    def _extract_constructor(self, ctor_decl):
        """提取构造函数"""
        try:
            modifiers = list(ctor_decl.modifiers) if ctor_decl.modifiers else []
            visibility = self._extract_visibility(modifiers)
            other_modifiers = [m for m in modifiers if m not in ['public', 'private', 'protected']]
            parameters = [{"type": self._type_to_string(param.type), "name": param.name} for param in ctor_decl.parameters] if ctor_decl.parameters else []
            param_str = ", ".join([f"{p['type']} {p['name']}" for p in parameters])
            signature = f"{visibility} {' '.join(other_modifiers)} {ctor_decl.name}({param_str})"

            node = {
                "type": "constructor",
                "name": ctor_decl.name,
                "visibility": visibility,
                "modifiers": other_modifiers,
                "parameters": parameters,
                "signature": signature
            }
            self.nodes.append(node)
        except Exception:
            pass

    def _type_to_string(self, type_node):
        """将类型节点转换为字符串"""
        if type_node is None:
            return 'void'
        return type_node.name if hasattr(type_node, 'name') else str(type_node)

    def _extract_visibility(self, modifiers):
        """提取可见性修饰符"""
        for modifier in modifiers:
            if modifier in ['public', 'private', 'protected']:
                return modifier
        return 'package'

    def _generate_summary(self) -> Dict[str, Any]:
        """生成代码结构摘要"""
        # 统计各类成员数量
        fields = [node for node in self.nodes if node['type'] == 'field']
        methods = [node for node in self.nodes if node['type'] == 'method']
        constructors = [node for node in self.nodes if node['type'] == 'constructor']

        # 按可见性统计方法数量
        public_methods = [m for m in methods if m.get('visibility') == 'public']
        private_methods = [m for m in methods if m.get('visibility') == 'private']
        protected_methods = [m for m in methods if m.get('visibility') == 'protected']
        package_methods = [m for m in methods if m.get('visibility') == 'package']

        summary = {
            'package': self.package_name,
            'imports': self.imports,
            'class': self.class_info,
            'structure': {
                'fields': fields,
                'methods': methods,
                'constructors': constructors
            },
            'metrics': {
                'total_fields': len(fields),
                'total_constructors': len(constructors),
                'total_methods': len(methods),
                'public_methods': len(public_methods),
                'private_methods': len(private_methods),
                'protected_methods': len(protected_methods),
                'package_methods': len(package_methods)
            }
        }
        return summary


def generate_structure_prompt(analysis_result: Dict[str, Any]) -> str:
    """生成结构化的代码分析提示"""
    try:
        # 检查是否有错误
        if analysis_result.get('error', False):
            return "AST解析异常，无法提供有效的文件级信息"

        lines = []

        # 标题和交互指导
        lines.append("JAVA CODE STRUCTURE ANALYSIS")

        # 基本信息
        if analysis_result.get('package'):
            lines.append(f"Package: {analysis_result['package']}")

        # 类信息
        if analysis_result.get('class'):
            class_info = analysis_result['class']
            class_parts = []

            if class_info.get('visibility') != 'package':
                class_parts.append(class_info['visibility'])

            if class_info.get('modifiers'):
                class_parts.extend(class_info['modifiers'])

            class_parts.append(class_info.get('type', 'class'))
            class_parts.append(class_info.get('name', 'Unknown'))

            class_line = f"Class: {' '.join(class_parts)}"

            if class_info.get('extends'):
                class_line += f" extends {', '.join(class_info['extends'])}"
            if class_info.get('implements'):
                class_line += f" implements {', '.join(class_info['implements'])}"

            lines.append(class_line)

        lines.append("")

        # 统计概览
        metrics = analysis_result.get('metrics', {})
        lines.append("OVERVIEW:")
        lines.append(f"  Total Fields: {metrics.get('total_fields', 0)}")
        lines.append(f"  Total Constructors: {metrics.get('total_constructors', 0)}")
        lines.append(f"  Total Methods: {metrics.get('total_methods', 0)}")
        lines.append(f"    - Public: {metrics.get('public_methods', 0)}")
        lines.append(f"    - Private: {metrics.get('private_methods', 0)}")
        lines.append(f"    - Protected: {metrics.get('protected_methods', 0)}")
        lines.append(f"    - Package: {metrics.get('package_methods', 0)}")
        lines.append("")

        # 字段详情（带签名）
        structure = analysis_result.get('structure', {})
        if structure.get('fields'):
            lines.append("FIELDS:")
            for field in structure['fields']:
                lines.append(f"  {field.get('signature', 'unknown signature')}")
            lines.append("")

        # 构造函数详情（带签名）
        if structure.get('constructors'):
            lines.append("CONSTRUCTORS:")
            for ctor in structure['constructors']:
                lines.append(f"  [{ctor.get('signature', 'unknown signature')}]")
            lines.append("")

        # 方法详情（带签名，按可见性分组）
        if structure.get('methods'):
            public_methods = [m for m in structure['methods'] if m.get('visibility') == 'public']
            private_methods = [m for m in structure['methods'] if m.get('visibility') == 'private']
            protected_methods = [m for m in structure['methods'] if m.get('visibility') == 'protected']
            package_methods = [m for m in structure['methods'] if m.get('visibility') == 'package']

            if public_methods:
                lines.append("PUBLIC METHODS:")
                for method in public_methods:
                    lines.append(f"  [{method.get('signature', 'unknown signature')}]")
                lines.append("")

            if protected_methods:
                lines.append("PROTECTED METHODS:")
                for method in protected_methods:
                    lines.append(f"  [{method.get('signature', 'unknown signature')}]")
                lines.append("")

            if package_methods:
                lines.append("PACKAGE METHODS:")
                for method in package_methods:
                    lines.append(f"  [{method.get('signature', 'unknown signature')}]")
                lines.append("")

            if private_methods:
                lines.append("PRIVATE METHODS:")
                for method in private_methods:
                    lines.append(f"  [{method.get('signature', 'unknown signature')}]")
                lines.append("")

        # 底部提醒
        lines.append("=" * 50)

        return '\n'.join(lines)
    except Exception:
        return "AST解析异常，无法提供有效的文件级信息"


class JavaStructureAPI:
    @staticmethod
    def parse_java_structure(content: str) -> str:
        """解析Java文件内容并生成结构化提示信息，若异常返回错误信息"""
        try:
            analyzer = JavaLangAnalyzer()
            result = analyzer.parse_content(content)
            return generate_structure_prompt(result)
        except Exception:
            return "AST解析异常，无法提供有效的文件级信息"

if __name__ == "__main__":
    # 测试代码
    test_content = """/*******************************************************************************
 *   The MIT License (MIT)
 *
 *   Copyright (c) 2014-2017 Marc de Verdelhan, 2017-2018 Ta4j Organization 
 *   & respective authors (see AUTHORS)
 *
 *   Permission is hereby granted, free of charge, to any person obtaining a copy of
 *   this software and associated documentation files (the "Software"), to deal in
 *   the Software without restriction, including without limitation the rights to
 *   use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of
 *   the Software, and to permit persons to whom the Software is furnished to do so,
 *   subject to the following conditions:
 *
 *   The above copyright notice and this permission notice shall be included in all
 *   copies or substantial portions of the Software.
 *
 *   THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *   IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 *   FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 *   COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER
 *   IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN
 *   CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 *******************************************************************************/
package org.ta4j.core.analysis.criteria;

import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.ta4j.core.AnalysisCriterion;
import org.ta4j.core.CriterionFactory;
import org.ta4j.core.num.BigDecimalNum;
import org.ta4j.core.num.DoubleNum;
import org.ta4j.core.num.Num;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

@RunWith(Parameterized.class)
public abstract class AbstractCriterionTest {

    private final CriterionFactory factory;
    protected final Function<Number, Num> numFunction;

    @Parameterized.Parameters(name = "Test Case: {index} (0=BigDecimalNum, 1=DoubleNum)")
    public static List<Function<Number, Num>> function(){
        return Arrays.asList(BigDecimalNum::valueOf, DoubleNum::valueOf);
    }
    /**
     * Constructor.
     * 
     * @param factory CriterionFactory for building an AnalysisCriterion given
     *            parameters
     */
    public AbstractCriterionTest(CriterionFactory factory, Function<Number, Num> numFunction) {
        this.factory = factory;
        this.numFunction = numFunction;
    }

    public AbstractCriterionTest(Function<Number, Num> numFunction){
        this.factory = null;
        this.numFunction = numFunction;
    }

    /**
     * Generates an AnalysisCriterion given criterion parameters.
     * 
     * @param params criterion parameters
     * @return AnalysisCriterion given parameters
     */
    public AnalysisCriterion getCriterion(Object... params) {
        return factory.getCriterion(params);
    }

    public Num numOf(Number n){
        return numFunction.apply(n);
    }

}"""


    api = JavaStructureAPI()
    print(api.parse_java_structure(test_content))
