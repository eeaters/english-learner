#!/usr/bin/env python3
"""
模块文档生成脚本

用法示例：
1. 交互式生成：
   python scripts/generate_docs.py

2. 命令行参数生成：
   python scripts/generate_docs.py --module "订单模块" --name order --output ./docs/modules/order
"""

import os
import sys
import argparse
from datetime import datetime

class ModuleDocGenerator:
    def __init__(self, skill_path):
        """初始化生成器"""
        self.skill_path = skill_path
        self.template_path = os.path.join(skill_path, 'assets', 'templates')

    def load_template(self, template_name):
        """加载模板文件"""
        template_file = os.path.join(self.template_path, template_name)
        with open(template_file, 'r', encoding='utf-8') as f:
            return f.read()

    def replace_placeholders(self, template, data):
        """替换模板占位符"""
        result = template
        for key, value in data.items():
            placeholder = f"{{{key}}}"
            result = result.replace(placeholder, value)
        return result

    def generate_readme(self, data):
        """生成 README.md"""
        template = self.load_template('README.template.md')

        # 构建功能列表
        function_list = ""
        for idx, func in enumerate(data.get('functions', []), 1):
            function_list += f"{idx}. **{func['name']}** - {func['description']}\n"

        # 构建技术要点
        tech_points = ""
        for idx, tech in enumerate(data.get('technologies', []), 1):
            tech_points += f"- {tech}\n"

        replacements = {
            'MODULE_NAME': data.get('module_name', ''),
            'MODULE_DESCRIPTION': data.get('module_description', ''),
            'FUNCTION_LIST': function_list,
            'TECH_POINTS': tech_points,
            'DATE': datetime.now().strftime('%Y-%m-%d')
        }

        return self.replace_placeholders(template, replacements)

    def generate_requirements(self, data):
        """生成 requirements.md"""
        template = self.load_template('requirements.template.md')

        # 构建数据模型表格
        data_model_table = "| 字段 | 类型 | 必填 | 约束规则 |\n|---------|--------|----|----------|\n"
        for field in data.get('data_model', []):
            data_model_table += f"| {field['name']} | {field['type']} | {field['required']} | {field['constraints']} |\n"

        # 构建功能需求
        function_requirements = ""
        for func in data.get('functions', []):
            function_requirements += f"### {func['name']}\n\n"
            function_requirements += f"#### 业务流程\n\n{func.get('workflow', '待补充')}\n\n"
            function_requirements += f"#### 业务规则\n\n{func.get('rules', '待补充')}\n\n"

        replacements = {
            'MODULE_NAME': data.get('module_name', ''),
            'MODULE_OVERVIEW': data.get('module_description', ''),
            'DATA_MODEL_TABLE': data_model_table,
            'FUNCTION_REQUIREMENTS': function_requirements,
            'THIRD_PARTY_SERVICE_TITLE': data.get('third_party_title', '第三方服务'),
            'THIRD_PARTY_SERVICE_CONTENT': data.get('third_party_content', '无'),
            'SECURITY_REQUIREMENTS': data.get('security', '待补充'),
            'EXCEPTION_HANDLING': data.get('exceptions', '待补充')
        }

        return self.replace_placeholders(template, replacements)

    def validate_ddl_comments(self, ddl):
        """验证 DDL 语句中的字段是否都有 COMMENT 注释"""
        import re

        # 提取所有字段定义行
        lines = ddl.split('\n')
        field_lines = [line for line in lines if '`' in line and 'BIGINT' in line or 'VARCHAR' in line or 'INT' in line or 'DECIMAL' in line or 'DATETIME' in line or 'TEXT' in line]

        missing_comments = []
        for line in field_lines:
            if 'COMMENT' not in line.upper():
                # 提取字段名
                match = re.search(r'`([^`]+)`', line)
                if match:
                    field_name = match.group(1)
                    missing_comments.append(field_name)

        return missing_comments

    def generate_database_design(self, data):
        """生成 database-design.md"""
        template = self.load_template('database-design.template.md')

        # 构建表定义
        tables = ""
        for table in data.get('tables', []):
            tables += f"## {table['name']}\n\n"

            # 验证 DDL 中的字段是否有 COMMENT 注释
            if table.get('ddl'):
                missing_comments = self.validate_ddl_comments(table['ddl'])
                if missing_comments:
                    print(f"⚠️  警告：表 {table['name']} 中以下字段缺少 COMMENT 注释：{', '.join(missing_comments)}")

            # 添加表描述（不超过150字）
            if table.get('description'):
                desc = table['description']
                if len(desc) > 150:
                    print(f"⚠️  警告：表 {table['name']} 的描述超过150字，当前长度：{len(desc)}")
                tables += f"**表说明**：{desc}\n\n"

            # 添加 DDL（建表语句）
            tables += "### DDL（建表语句）\n\n"
            tables += "```sql\n"
            tables += table['ddl']
            tables += "\n```\n\n"

            # 添加 DML（测试数据）
            if table.get('dml'):
                tables += "### DML（测试数据）\n\n"
                tables += "```sql\n"
                tables += table['dml']
                tables += "\n```\n\n"

            tables += "---\n\n"

        replacements = {
            'MODULE_NAME': data.get('module_name', ''),
            'TABLES': tables
        }

        return self.replace_placeholders(template, replacements)

    def generate_api_design(self, data):
        """生成 api-design.md"""
        template = self.load_template('api-design.template.md')

        # 构建接口概览表格
        api_overview = "| 序号 | 接口名称 | HTTP方法 | 路径 | 说明 |\n|----|----------|--------|------|------|\n"
        for idx, api in enumerate(data.get('apis', []), 1):
            api_overview += f"| {idx} | {api['name']} | {api['method']} | {api['path']} | {api['description']} |\n"

        # 构建接口详情
        api_details = ""
        for api in data.get('apis', []):
            api_details += f"### {api['name']}\n\n"
            api_details += f"#### 接口信息\n"
            api_details += f"- **路径**: `{api['path']}`\n"
            api_details += f"- **方法**: `{api['method']}`\n"
            api_details += f"- **认证**: {'需要' if api.get('auth_required') else '不需要'}\n\n"

            if api.get('request_params'):
                api_details += f"#### 请求参数\n\n```json\n{api['request_params']}\n```\n\n"
                api_details += "| 字段 | 类型 | 必填 | 约束规则 |\n"
                api_details += "|-------|--------|----|----------|\n"
                for param in api.get('params_table', []):
                    api_details += f"| {param['name']} | {param['type']} | {param['required']} | {param['constraints']} |\n"
                api_details += "\n"

            api_details += f"#### 参数验证规则\n\n{api.get('validation_rules', '待补充')}\n\n"

            if api.get('response_example'):
                api_details += f"#### 响应\n\n**成功 (200)**\n```json\n{api['response_example']}\n```\n\n"

            api_details += "---\n\n"

        # 构建数据模型
        data_model_ts = ""
        for model in data.get('data_types', []):
            data_model_ts += f"### {model['name']}（{model['description']}）\n\n"
            data_model_ts += "```typescript\n"
            data_model_ts += f"interface {model['name']} {{\n"
            for field in model.get('fields', []):
                optional = "?" if field.get('optional') else ""
                data_model_ts += f"  {field['name']}{optional}: {field['type']};  // {field['description']}\n"
            data_model_ts += "}\n"
            data_model_ts += "```\n\n"

        # 构建错误码
        error_codes = "| 错误码 | 说明 |\n|------|------|\n"
        for error in data.get('error_codes', []):
            error_codes += f"| {error['code']} | {error['description']} |\n"

        # 构建调用示例
        api_examples = ""
        for api in data.get('apis', []):
            if api.get('curl_example'):
                api_examples += f"### {api['name']}\n\n```bash\n{api['curl_example']}\n```\n\n"

        replacements = {
            'MODULE_NAME': data.get('module_name', ''),
            'API_OVERVIEW_TABLE': api_overview,
            'API_DETAILS': api_details,
            'DATA_MODEL_TYPESCRIPT': data_model_ts,
            'ERROR_CODES': error_codes,
            'API_EXAMPLES': api_examples,
            'DATE': datetime.now().strftime('%Y-%m-%d')
        }

        return self.replace_placeholders(template, replacements)

    def generate_all(self, data, output_dir):
        """生成所有文档"""
        # 创建输出目录
        os.makedirs(output_dir, exist_ok=True)

        # 生成文件
        files = {
            'README.md': self.generate_readme(data),
            'requirements.md': self.generate_requirements(data),
            'database-design.md': self.generate_database_design(data),
            'api-design.md': self.generate_api_design(data)
        }

        for filename, content in files.items():
            filepath = os.path.join(output_dir, filename)
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"✅ 已生成: {filepath}")


def main():
    parser = argparse.ArgumentParser(description='生成模块文档')
    parser.add_argument('--module', help='模块中文名称（如：订单模块）')
    parser.add_argument('--name', help='模块英文名称（如：order）')
    parser.add_argument('--output', help='输出目录（如：./docs/modules/order）')
    parser.add_argument('--skill-path', default='/Users/yujie/.claude/plugins/cache/anthropic-agent-skills/document-skills/69c0b1a06741/skills/module-docs-generator', help='Skill路径')

    args = parser.parse_args()

    # 如果提供了命令行参数，直接生成
    if args.module and args.name and args.output:
        print(f"🚀 生成模块文档: {args.module}")
        print(f"📁 输出目录: {args.output}")
        print("\n⚠️  注意: 使用命令行参数时，生成的文档需要手动编辑补充详细信息")
        print("   建议使用交互式模式或让 Claude 辅助完善文档内容\n")

        # 这里需要用户提供详细的数据，或者生成最小化模板
        # 实际使用时，应该通过交互式输入或配置文件提供
        print("❌ 错误: 命令行模式需要提供完整的数据，请使用交互式模式或让 Claude 调用")
        sys.exit(1)

    # 否则显示使用说明
    print("""
📚 模块文档生成器

这个脚本应该由 Claude 调用，而不是直接运行。

Claude 会：
1. 收集模块信息（功能、数据模型、API等）
2. 调用此脚本生成文档
3. 完善和补充文档内容

示例用法（由 Claude 调用）：
```python
generator = ModuleDocGenerator(skill_path)
data = {
    'module_name': '订单模块',
    'module_description': '订单模块负责订单创建、支付、发货等流程管理',
    'functions': [...],
    'data_model': [...],
    'tables': [...],
    'apis': [...]
}
generator.generate_all(data, './docs/modules/order')
```
""")


if __name__ == '__main__':
    main()
