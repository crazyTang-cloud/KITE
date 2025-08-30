import os
import json
import tkinter as tk
from tkinter import ttk, scrolledtext, messagebox, filedialog
from typing import Dict, List, Optional
import webbrowser
from dataclasses import dataclass
from pathlib import Path
from datetime import datetime
import difflib
import tkinter.font as tkfont
import shutil

@dataclass
class SampleInfo:
    """样本信息"""
    commit_id: str
    sample_num: int
    sample_path: str
    combination_type: str
    match_score: Optional[float]
    prod_old_content: str
    prod_new_content: str
    test_old_content: str
    test_new_content: str
    setting_data: Dict
    github_urls: Dict

class SampleReviewTool:
    """样本审查工具"""

    def __init__(self):
        self.root = tk.Tk()
        self.root.title("RegFuncMiner")
        self.root.geometry("1200x800")

        # 数据
        self.base_dir = ""
        self.all_samples = []
        self.filtered_samples = []
        self.current_index = 0
        self.not_found_marker = "// Method not found in this version"

        # 审查记录
        self.review_results = {}  # {sample_path: {"rating": str, "notes": str}}
        self.review_file = "review_results.json"

        # 👈 添加这一行
        self.copy_target_dir = ""

        self.setup_ui()
        self.load_review_results()

    def set_code_font(self, widget):
        font_family = "JetBrains Mono"
        try:
            code_font = tkfont.Font(family="微软雅黑", size=14)  # 调小一点
        except:
            try:
                code_font = tkfont.Font(family="Fira Code", size=11)
            except:
                code_font = tkfont.Font(family="Consolas", size=11)
        widget.configure(font=code_font)

    def set_info_font(self, widget):
        try:
            info_font = tkfont.Font(family="微软雅黑", size=11)  # 更适合说明区
        except:
            info_font = tkfont.Font(family="Arial", size=11)
        widget.configure(font=info_font)

    def setup_ui(self):
        """设置UI界面"""
        main_frame = ttk.Frame(self.root)
        main_frame.pack(fill=tk.BOTH, expand=True, padx=10, pady=10)

        self.setup_control_panel(main_frame)

        # =========== 新增：用 PanedWindow 垂直分割内容区和审查区 ===========
        main_pane = ttk.PanedWindow(main_frame, orient=tk.VERTICAL)
        main_pane.pack(fill=tk.BOTH, expand=True)

        # 中间内容区（标签页）
        content_frame = ttk.Frame(main_pane)
        self.setup_content_area(content_frame)
        main_pane.add(content_frame, weight=30)  # weight越大分配空间越多

        # 底部审查区
        review_frame = ttk.Frame(main_pane)
        self.setup_review_panel(review_frame)
        main_pane.add(review_frame, weight=1)  # weight越小分配空间越少

    def setup_control_panel(self, parent):
        """设置控制面板"""
        control_frame = ttk.LabelFrame(parent, text="控制面板", padding=10)
        control_frame.pack(fill=tk.X, pady=(0, 10))

        # 第一行：目录选择和统计信息
        row1 = ttk.Frame(control_frame)
        row1.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(row1, text="数据目录:").pack(side=tk.LEFT)
        self.dir_var = tk.StringVar()
        dir_entry = ttk.Entry(row1, textvariable=self.dir_var, width=50)
        dir_entry.pack(side=tk.LEFT, padx=(5, 10))

        ttk.Button(row1, text="选择目录", command=self.select_directory).pack(side=tk.LEFT, padx=(0, 10))
        ttk.Button(row1, text="加载数据", command=self.load_data).pack(side=tk.LEFT, padx=(0, 20))

        self.stats_label = ttk.Label(row1, text="未加载数据")
        self.stats_label.pack(side=tk.LEFT)

        # 第二行：组合类型筛选
        row2 = ttk.Frame(control_frame)
        row2.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(row2, text="组合类型筛选:").pack(side=tk.LEFT)
        self.combination_var = tk.StringVar()
        self.combination_combo = ttk.Combobox(row2, textvariable=self.combination_var, width=30, state="readonly")
        self.combination_combo.pack(side=tk.LEFT, padx=(5, 10))
        self.combination_combo.bind("<<ComboboxSelected>>", self.filter_samples)

        ttk.Button(row2, text="筛选", command=self.filter_samples).pack(side=tk.LEFT, padx=(0, 20))

        self.filter_stats_label = ttk.Label(row2, text="")
        self.filter_stats_label.pack(side=tk.LEFT)

        # 第三行：导航控制
        row3 = ttk.Frame(control_frame)
        row3.pack(fill=tk.X)

        ttk.Button(row3, text="⏮ 第一个", command=self.goto_first).pack(side=tk.LEFT, padx=(0, 5))
        ttk.Button(row3, text="⏪ 上一个", command=self.goto_previous).pack(side=tk.LEFT, padx=(0, 5))

        self.current_label = ttk.Label(row3, text="0/0")
        self.current_label.pack(side=tk.LEFT, padx=10)

        ttk.Button(row3, text="下一个 ⏩", command=self.goto_next).pack(side=tk.LEFT, padx=(5, 0))
        ttk.Button(row3, text="最后一个 ⏭", command=self.goto_last).pack(side=tk.LEFT, padx=(5, 20))

        # 跳转到指定样本
        ttk.Label(row3, text="跳转到:").pack(side=tk.LEFT, padx=(20, 5))
        self.goto_var = tk.StringVar()
        goto_entry = ttk.Entry(row3, textvariable=self.goto_var, width=8)
        goto_entry.pack(side=tk.LEFT, padx=(0, 5))
        ttk.Button(row3, text="跳转", command=self.goto_index).pack(side=tk.LEFT)

    def setup_content_area(self, parent):
        """设置内容显示区域"""
        content_frame = ttk.LabelFrame(parent, text="样本内容", padding=10)
        content_frame.pack(fill=tk.BOTH, expand=True, pady=(0, 10))

        # 创建笔记本控件（标签页）
        self.notebook = ttk.Notebook(content_frame)
        self.notebook.pack(fill=tk.BOTH, expand=True)

        # 概览标签页
        self.setup_overview_tab()

        # 生产方法标签页
        self.setup_production_tab()

        # 测试方法标签页
        self.setup_test_tab()

        # 元数据标签页
        self.setup_metadata_tab()

    def setup_overview_tab(self):
        """设置概览标签页"""
        overview_frame = ttk.Frame(self.notebook)
        self.notebook.add(overview_frame, text="📋 概览")

        # 样本基本信息
        info_frame = ttk.LabelFrame(overview_frame, text="样本信息", padding=10)
        info_frame.pack(fill=tk.X, pady=(0, 10))

        self.sample_info_text = scrolledtext.ScrolledText(info_frame, height=8, wrap=tk.WORD)
        self.sample_info_text.pack(fill=tk.BOTH, expand=True)
        self.set_info_font(self.sample_info_text)

        # 变更摘要
        summary_frame = ttk.LabelFrame(overview_frame, text="变更摘要", padding=10)
        summary_frame.pack(fill=tk.BOTH, expand=True)

        self.summary_text = scrolledtext.ScrolledText(summary_frame, height=10, wrap=tk.WORD)
        self.summary_text.pack(fill=tk.BOTH, expand=True)
        self.set_info_font(self.summary_text)

    def setup_production_tab(self):
        """设置生产方法标签页"""
        prod_frame = ttk.Frame(self.notebook)
        self.notebook.add(prod_frame, text="🏭 生产方法")

        # 创建分割窗口
        prod_paned = ttk.PanedWindow(prod_frame, orient=tk.HORIZONTAL)
        prod_paned.pack(fill=tk.BOTH, expand=True)

        # 旧版本
        old_frame = ttk.LabelFrame(prod_paned, text="旧版本 (old_product.java)", padding=5)
        self.prod_old_text = scrolledtext.ScrolledText(old_frame, wrap=tk.NONE)
        self.prod_old_text.pack(fill=tk.BOTH, expand=True)
        self.set_code_font(self.prod_old_text)
        prod_paned.add(old_frame)

        # 新版本
        new_frame = ttk.LabelFrame(prod_paned, text="新版本 (new_product.java)", padding=5)
        self.prod_new_text = scrolledtext.ScrolledText(new_frame, wrap=tk.NONE)
        self.prod_new_text.pack(fill=tk.BOTH, expand=True)
        self.set_code_font(self.prod_new_text)
        prod_paned.add(new_frame)

    def setup_test_tab(self):
        """设置测试方法标签页"""
        test_frame = ttk.Frame(self.notebook)
        self.notebook.add(test_frame, text="🧪 测试方法")

        # 创建分割窗口
        test_paned = ttk.PanedWindow(test_frame, orient=tk.HORIZONTAL)
        test_paned.pack(fill=tk.BOTH, expand=True)

        # 旧版本
        old_frame = ttk.LabelFrame(test_paned, text="旧版本 (old_test.java)", padding=5)
        self.test_old_text = scrolledtext.ScrolledText(old_frame, wrap=tk.NONE)
        self.test_old_text.pack(fill=tk.BOTH, expand=True)
        self.set_code_font(self.test_old_text)
        test_paned.add(old_frame)

        # 新版本
        new_frame = ttk.LabelFrame(test_paned, text="新版本 (new_test.java)", padding=5)
        self.test_new_text = scrolledtext.ScrolledText(new_frame, wrap=tk.NONE)
        self.test_new_text.pack(fill=tk.BOTH, expand=True)
        self.set_code_font(self.test_new_text)
        test_paned.add(new_frame)

    def setup_metadata_tab(self):
        """设置元数据标签页"""
        meta_frame = ttk.Frame(self.notebook)
        self.notebook.add(meta_frame, text="📊 元数据")

        # GitHub链接区域
        links_frame = ttk.LabelFrame(meta_frame, text="GitHub链接", padding=10)
        links_frame.pack(fill=tk.X, pady=(0, 10))

        self.setup_github_links(links_frame)

        # 详细元数据
        details_frame = ttk.LabelFrame(meta_frame, text="详细信息", padding=10)
        details_frame.pack(fill=tk.BOTH, expand=True)

        self.metadata_text = scrolledtext.ScrolledText(details_frame, wrap=tk.WORD)
        self.metadata_text.pack(fill=tk.BOTH, expand=True)
        self.set_info_font(self.metadata_text)

    def setup_github_links(self, parent):
        """设置GitHub链接按钮"""
        # 第一行：commit和diff链接
        row1 = ttk.Frame(parent)
        row1.pack(fill=tk.X, pady=(0, 5))

        self.commit_btn = ttk.Button(row1, text="🔗 查看Commit", command=self.open_commit_url)
        self.commit_btn.pack(side=tk.LEFT, padx=(0, 10))

        self.diff_btn = ttk.Button(row1, text="🔍 查看Diff", command=self.open_diff_url)
        self.diff_btn.pack(side=tk.LEFT)

        # 第二行：生产方法链接
        row2 = ttk.Frame(parent)
        row2.pack(fill=tk.X, pady=(0, 5))

        ttk.Label(row2, text="生产方法:").pack(side=tk.LEFT)
        self.prod_old_btn = ttk.Button(row2, text="旧版本", command=self.open_prod_old_url)
        self.prod_old_btn.pack(side=tk.LEFT, padx=(10, 5))

        self.prod_new_btn = ttk.Button(row2, text="新版本", command=self.open_prod_new_url)
        self.prod_new_btn.pack(side=tk.LEFT)

        # 第三行：测试方法链接
        row3 = ttk.Frame(parent)
        row3.pack(fill=tk.X)

        ttk.Label(row3, text="测试方法:").pack(side=tk.LEFT)
        self.test_old_btn = ttk.Button(row3, text="旧版本", command=self.open_test_old_url)
        self.test_old_btn.pack(side=tk.LEFT, padx=(10, 5))

        self.test_new_btn = ttk.Button(row3, text="新版本", command=self.open_test_new_url)
        self.test_new_btn.pack(side=tk.LEFT)

    def setup_review_panel(self, parent):
        """设置审查面板"""
        review_frame = ttk.LabelFrame(parent, text="样本审查", padding=10)
        review_frame.pack(fill=tk.X)

        # 评级选择
        rating_frame = ttk.Frame(review_frame)
        rating_frame.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(rating_frame, text="评级:").pack(side=tk.LEFT)

        self.rating_var = tk.StringVar()
        ratings = [
            ("✅ 优秀 - 匹配准确", "excellent"),
            ("👍 良好 - 基本准确", "good"),
            ("⚠️ 一般 - 有待改进", "fair"),
            ("❌ 差 - 匹配错误", "poor"),
            ("❓ 需要进一步确认", "uncertain")
        ]

        for text, value in ratings:
            ttk.Radiobutton(rating_frame, text=text, variable=self.rating_var,
                            value=value).pack(side=tk.LEFT, padx=(10, 0))

        # 备注输入
        notes_frame = ttk.Frame(review_frame)
        notes_frame.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(notes_frame, text="备注:").pack(side=tk.LEFT)
        self.notes_var = tk.StringVar()
        notes_entry = ttk.Entry(notes_frame, textvariable=self.notes_var, width=80)
        notes_entry.pack(side=tk.LEFT, padx=(10, 0), fill=tk.X, expand=True)

        # 👈 新增：复制目标文件夹设置
        copy_frame = ttk.Frame(review_frame)
        copy_frame.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(copy_frame, text="复制目标:").pack(side=tk.LEFT)
        self.copy_dir_var = tk.StringVar(value=self.copy_target_dir)
        copy_entry = ttk.Entry(copy_frame, textvariable=self.copy_dir_var, width=50)
        copy_entry.pack(side=tk.LEFT, padx=(10, 5))

        ttk.Button(copy_frame, text="选择文件夹", command=self.select_copy_target).pack(side=tk.LEFT)

        # 操作按钮
        action_frame = ttk.Frame(review_frame)
        action_frame.pack(fill=tk.X)

        ttk.Button(action_frame, text="💾 保存评价", command=self.save_review).pack(side=tk.LEFT, padx=(0, 10))
        # 👈 新增复制按钮
        ttk.Button(action_frame, text="📁 复制样本", command=self.copy_current_sample).pack(side=tk.LEFT, padx=(0, 10))
        ttk.Button(action_frame, text="📋 导出结果", command=self.export_reviews).pack(side=tk.LEFT, padx=(0, 10))
        ttk.Button(action_frame, text="📊 查看统计", command=self.show_review_stats).pack(side=tk.LEFT, padx=(0, 20))

        # 快速导航按钮
        ttk.Button(action_frame, text="⏭ 保存并下一个", command=self.save_and_next).pack(side=tk.RIGHT)

    def select_directory(self):
        """选择数据目录"""
        directory = filedialog.askdirectory(title="选择方法对数据目录")
        if directory:
            self.dir_var.set(directory)

    def load_data(self):
        """加载数据"""
        base_dir = self.dir_var.get()
        if not base_dir or not os.path.exists(base_dir):
            messagebox.showerror("错误", "请先选择有效的数据目录")
            return

        self.base_dir = base_dir
        self.all_samples = []

        try:
            # 扫描所有样本
            for commit_dir in os.listdir(base_dir):
                commit_path = os.path.join(base_dir, commit_dir)
                if not os.path.isdir(commit_path):
                    continue

                for sample_dir in os.listdir(commit_path):
                    sample_path = os.path.join(commit_path, sample_dir)
                    if not (os.path.isdir(sample_path) and sample_dir.isdigit()):
                        continue

                    sample = self.load_sample(commit_dir, int(sample_dir), sample_path)
                    if sample:
                        self.all_samples.append(sample)

            # 统计组合类型
            combination_counts = {}
            for sample in self.all_samples:
                combo = sample.combination_type
                combination_counts[combo] = combination_counts.get(combo, 0) + 1

            # 更新UI
            combinations = ["全部"] + sorted(combination_counts.keys())
            self.combination_combo['values'] = combinations
            self.combination_var.set("全部")

            self.stats_label.config(
                text=f"加载完成: {len(self.all_samples)} 个样本，{len(combination_counts)} 种组合类型")

            # 初始显示所有样本
            self.filtered_samples = self.all_samples[:]
            self.current_index = 0
            self.update_display()

        except Exception as e:
            messagebox.showerror("错误", f"加载数据失败: {e}")

    def load_sample(self, commit_id: str, sample_num: int, sample_path: str) -> Optional[SampleInfo]:
        """加载单个样本"""
        try:
            # 读取四个Java文件
            prod_old = self.read_file_safe(os.path.join(sample_path, "old_product.java"))
            prod_new = self.read_file_safe(os.path.join(sample_path, "new_product.java"))
            test_old = self.read_file_safe(os.path.join(sample_path, "old_test.java"))
            test_new = self.read_file_safe(os.path.join(sample_path, "new_test.java"))

            # 读取setting.json
            setting_path = os.path.join(sample_path, "setting.json")
            setting_data = {}
            if os.path.exists(setting_path):
                with open(setting_path, 'r', encoding='utf-8') as f:
                    setting_data = json.load(f)

            # 计算组合类型
            combination_type = self.determine_combination_type(prod_old, prod_new, test_old, test_new)
            if "negative" in sample_path:
                combination_type = combination_type.split("|")[0] + "|Test:unchanged"

            # 提取GitHub链接
            github_urls = {
                'commit_url': setting_data.get('commit_url', ''),
                'diff_url': setting_data.get('diff_url', ''),
                'prod_file_old_url': setting_data.get('prod_file_old_url', ''),
                'prod_file_new_url': setting_data.get('prod_file_new_url', ''),
                'test_file_old_url': setting_data.get('test_file_old_url', ''),
                'test_file_new_url': setting_data.get('test_file_new_url', '')
            }

            return SampleInfo(
                commit_id=commit_id,
                sample_num=sample_num,
                sample_path=sample_path,
                combination_type=combination_type,
                match_score=setting_data.get('match_score'),
                prod_old_content=prod_old,
                prod_new_content=prod_new,
                test_old_content=test_old,
                test_new_content=test_new,
                setting_data=setting_data,
                github_urls=github_urls
            )

        except Exception as e:
            print(f"加载样本失败 {sample_path}: {e}")
            return None

    def read_file_safe(self, file_path: str) -> str:
        """安全读取文件"""
        if not os.path.exists(file_path):
            return "// 文件不存在"

        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                return f.read()
        except UnicodeDecodeError:
            try:
                with open(file_path, 'r', encoding='gbk') as f:
                    return f.read()
            except:
                return "// 文件读取失败"
        except:
            return "// 文件读取失败"

    def determine_combination_type(self, prod_old: str, prod_new: str, test_old: str, test_new: str) -> str:
        """确定组合类型"""

        def get_change_type(old_content: str, new_content: str) -> str:
            old_not_found = old_content.strip() == self.not_found_marker
            new_not_found = new_content.strip() == self.not_found_marker

            if old_not_found and not new_not_found:
                return "added"
            elif not old_not_found and new_not_found:
                return "removed"
            elif old_not_found and new_not_found:
                return "not_found"
            else:
                return "modified"

        prod_type = get_change_type(prod_old, prod_new)
        test_type = get_change_type(test_old, test_new)

        return f"Prod:{prod_type}|Test:{test_type}"

    def filter_samples(self, event=None):
        """筛选样本"""
        selected_combination = self.combination_var.get()

        if selected_combination == "全部":
            self.filtered_samples = self.all_samples[:]
        else:
            self.filtered_samples = [s for s in self.all_samples if s.combination_type == selected_combination]

        self.current_index = 0
        self.filter_stats_label.config(text=f"筛选结果: {len(self.filtered_samples)} 个样本")
        self.update_display()

    def update_display(self):
        """更新显示"""
        if not self.filtered_samples:
            self.clear_display()
            self.current_label.config(text="0/0")
            return

        # 更新当前位置显示
        self.current_label.config(text=f"{self.current_index + 1}/{len(self.filtered_samples)}")

        # 获取当前样本
        current_sample = self.filtered_samples[self.current_index]

        # 更新概览
        self.update_overview(current_sample)

        # 高亮diff显示生产方法
        self.highlight_diff_lines(self.prod_old_text, current_sample.prod_new_content, current_sample.prod_old_content)
        self.highlight_diff_lines(self.prod_new_text, current_sample.prod_old_content, current_sample.prod_new_content)
        # 高亮diff显示测试方法
        self.highlight_diff_lines(self.test_old_text, current_sample.test_new_content, current_sample.test_old_content)
        self.highlight_diff_lines(self.test_new_text, current_sample.test_old_content, current_sample.test_new_content)

        # 更新元数据
        self.update_metadata(current_sample)

        # 加载已有的审查结果
        self.load_current_review()

    def highlight_diff_lines(self, widget, old_content, new_content):
        """在ScrolledText中高亮有变更的行"""
        widget.config(state=tk.NORMAL)
        widget.delete(1.0, tk.END)
        widget.tag_config("changed", background="#fff7b2")  # 柔和黄色
        widget.tag_config("not_found", background="#ffcccc", foreground="#cc0000")  # 原有的特殊标记

        # 为空或not found特殊高亮
        if new_content.strip() == self.not_found_marker:
            widget.insert("1.0", new_content)
            widget.tag_add("not_found", 1.0, tk.END)
            widget.config(state=tk.DISABLED)
            return

        old_lines = old_content.splitlines()
        new_lines = new_content.splitlines()
        matcher = difflib.SequenceMatcher(None, old_lines, new_lines)
        line_no = 1
        for tag, i1, i2, j1, j2 in matcher.get_opcodes():
            if tag == 'equal':
                for line in new_lines[j1:j2]:
                    widget.insert(f"{line_no}.0", line + '\n')
                    line_no += 1
            elif tag in ('replace', 'insert'):
                for line in new_lines[j1:j2]:
                    widget.insert(f"{line_no}.0", line + '\n', "changed")
                    line_no += 1
            elif tag == 'delete':
                # 被删行不在新内容里，不显示
                pass
        widget.config(state=tk.DISABLED)

    def update_overview(self, sample: SampleInfo):
        """更新概览信息"""
        # 基本信息
        info_text = f"""样本信息:
Commit ID: {sample.commit_id}
样本编号: {sample.sample_num}
组合类型: {sample.combination_type}
匹配分数: {sample.match_score if sample.match_score is not None else "N/A"}
样本路径: {sample.sample_path}

方法信息:
生产方法: {sample.setting_data.get('prod_method_name', 'N/A')}
测试方法: {sample.setting_data.get('test_method_name', 'N/A')}
匹配原因: {sample.setting_data.get('match_reason', 'N/A')}
"""

        self.update_text_widget(self.sample_info_text, info_text)

        # 变更摘要
        summary_text = self.generate_change_summary(sample)
        self.update_text_widget(self.summary_text, summary_text)

    def generate_change_summary(self, sample: SampleInfo) -> str:
        """生成变更摘要"""

        def analyze_content(old_content: str, new_content: str, type_name: str) -> str:
            old_not_found = old_content.strip() == self.not_found_marker
            new_not_found = new_content.strip() == self.not_found_marker

            if old_not_found and new_not_found:
                return f"{type_name}: 两个版本都不存在"
            elif old_not_found:
                return f"{type_name}: 新增 (原来不存在)"
            elif new_not_found:
                return f"{type_name}: 删除 (现在不存在)"
            elif old_content.strip() == new_content.strip():
                return f"{type_name}: 未变更 (内容相同)"
            else:
                old_lines = len(old_content.split('\n'))
                new_lines = len(new_content.split('\n'))
                return f"{type_name}: 修改 (从{old_lines}行 -> {new_lines}行)"

        prod_summary = analyze_content(sample.prod_old_content, sample.prod_new_content, "生产方法")
        test_summary = analyze_content(sample.test_old_content, sample.test_new_content, "测试方法")

        return f"""变更分析:

{prod_summary}

{test_summary}

详细变更:
- 生产文件: {sample.setting_data.get('prod_file_path', 'N/A')}
- 测试文件: {sample.setting_data.get('test_file_path', 'N/A')}
"""

    def update_metadata(self, sample: SampleInfo):
        """更新元数据显示"""
        metadata_text = json.dumps(sample.setting_data, indent=2, ensure_ascii=False)
        self.update_text_widget(self.metadata_text, metadata_text)

    def update_text_widget(self, widget, content: str):
        """更新文本组件内容"""
        widget.config(state=tk.NORMAL)
        widget.delete(1.0, tk.END)
        widget.insert(1.0, content)
        widget.config(state=tk.DISABLED)
        # 特殊内容自动高亮
        if content.strip() == self.not_found_marker:
            widget.tag_add("not_found", 1.0, tk.END)
            widget.tag_config("not_found", background="#ffcccc", foreground="#cc0000")

    def clear_display(self):
        """清空显示"""
        for widget in [self.sample_info_text, self.summary_text,
                       self.prod_old_text, self.prod_new_text,
                       self.test_old_text, self.test_new_text,
                       self.metadata_text]:
            widget.config(state=tk.NORMAL)
            widget.delete(1.0, tk.END)
            widget.config(state=tk.DISABLED)

    # 导航方法
    def goto_first(self):
        if self.filtered_samples:
            self.current_index = 0
            self.update_display()

    def goto_previous(self):
        if self.filtered_samples and self.current_index > 0:
            self.current_index -= 1
            self.update_display()

    def goto_next(self):
        if self.filtered_samples and self.current_index < len(self.filtered_samples) - 1:
            self.current_index += 1
            self.update_display()

    def goto_last(self):
        if self.filtered_samples:
            self.current_index = len(self.filtered_samples) - 1
            self.update_display()

    def goto_index(self):
        try:
            index = int(self.goto_var.get()) - 1  # 用户输入是1-based
            if 0 <= index < len(self.filtered_samples):
                self.current_index = index
                self.update_display()
                self.goto_var.set("")
            else:
                messagebox.showerror("错误", f"索引超出范围 (1-{len(self.filtered_samples)})")
        except ValueError:
            messagebox.showerror("错误", "请输入有效的数字")

    # GitHub链接方法
    def open_commit_url(self):
        self._open_url('commit_url')

    def open_diff_url(self):
        self._open_url('diff_url')

    def open_prod_old_url(self):
        self._open_url('prod_file_old_url')

    def open_prod_new_url(self):
        self._open_url('prod_file_new_url')

    def open_test_old_url(self):
        self._open_url('test_file_old_url')

    def open_test_new_url(self):
        self._open_url('test_file_new_url')

    def _open_url(self, url_key: str):
        """打开URL"""
        if not self.filtered_samples:
            return

        current_sample = self.filtered_samples[self.current_index]
        url = current_sample.github_urls.get(url_key, '')

        if url:
            webbrowser.open(url)
        else:
            messagebox.showwarning("警告", f"没有找到{url_key}链接")

    # 审查相关方法
    def load_current_review(self):
        """加载当前样本的审查结果"""
        if not self.filtered_samples:
            return

        current_sample = self.filtered_samples[self.current_index]
        sample_key = current_sample.sample_path

        if sample_key in self.review_results:
            review = self.review_results[sample_key]
            self.rating_var.set(review.get('rating', ''))
            self.notes_var.set(review.get('notes', ''))
        else:
            self.rating_var.set('')
            self.notes_var.set('')

    def save_review(self):
        """保存当前样本的审查结果"""
        if not self.filtered_samples:
            return

        current_sample = self.filtered_samples[self.current_index]
        sample_key = current_sample.sample_path

        self.review_results[sample_key] = {
            'rating': self.rating_var.get(),
            'notes': self.notes_var.get(),
            'commit_id': current_sample.commit_id,
            'sample_num': current_sample.sample_num,
            'combination_type': current_sample.combination_type,
            'match_score': current_sample.match_score,
            'timestamp': datetime.now().isoformat()  # 修改这行
        }

        # 保存到文件
        self.save_review_results()
        messagebox.showinfo("成功", "审查结果已保存")

    def save_and_next(self):
        """保存并跳转到下一个"""
        self.save_review()
        self.goto_next()

    def load_review_results(self):
        """加载审查结果"""
        try:
            if os.path.exists(self.review_file):
                with open(self.review_file, 'r', encoding='utf-8') as f:
                    self.review_results = json.load(f)
        except Exception as e:
            print(f"加载审查结果失败: {e}")
            self.review_results = {}

    def save_review_results(self):
        """保存审查结果到文件"""
        try:
            with open(self.review_file, 'w', encoding='utf-8') as f:
                json.dump(self.review_results, f, indent=2, ensure_ascii=False)
        except Exception as e:
            print(f"保存审查结果失败: {e}")

    def export_reviews(self):
        """导出审查结果"""
        if not self.review_results:
            messagebox.showwarning("警告", "没有审查结果可导出")
            return

        file_path = filedialog.asksaveasfilename(
            title="导出审查结果",
            defaultextension=".json",
            filetypes=[("JSON files", "*.json"), ("All files", "*.*")]
        )

        if file_path:
            try:
                with open(file_path, 'w', encoding='utf-8') as f:
                    json.dump(self.review_results, f, indent=2, ensure_ascii=False)
                messagebox.showinfo("成功", f"审查结果已导出到: {file_path}")
            except Exception as e:
                messagebox.showerror("错误", f"导出失败: {e}")

    def show_review_stats(self):
        """显示审查统计"""
        if not self.review_results:
            messagebox.showwarning("警告", "没有审查结果")
            return

        # 统计各评级数量
        rating_counts = {}
        for review in self.review_results.values():
            rating = review.get('rating', 'unknown')
            rating_counts[rating] = rating_counts.get(rating, 0) + 1

        # 创建统计窗口
        stats_window = tk.Toplevel(self.root)
        stats_window.title("审查统计")
        stats_window.geometry("400x300")

        stats_text = scrolledtext.ScrolledText(stats_window, wrap=tk.WORD)
        stats_text.pack(fill=tk.BOTH, expand=True, padx=10, pady=10)
        self.set_info_font(stats_text)

        # 生成统计报告
        total_reviewed = len(self.review_results)
        total_samples = len(self.all_samples)
        progress = (total_reviewed / total_samples * 100) if total_samples > 0 else 0

        report = f"""审查进度统计
================
总样本数: {total_samples}
已审查数: {total_reviewed}
完成度: {progress:.1f}%

评级分布:
"""

        rating_names = {
            'excellent': '✅ 优秀',
            'good': '👍 良好',
            'fair': '⚠️ 一般',
            'poor': '❌ 差',
            'uncertain': '❓ 需要确认'
        }

        for rating, count in sorted(rating_counts.items()):
            name = rating_names.get(rating, rating)
            percentage = (count / total_reviewed * 100) if total_reviewed > 0 else 0
            report += f"{name}: {count} ({percentage:.1f}%)\n"

        stats_text.insert(1.0, report)
        stats_text.config(state=tk.DISABLED)

    def select_copy_target(self):
        """选择复制目标文件夹"""
        directory = filedialog.askdirectory(title="选择复制目标文件夹")
        if directory:
            self.copy_target_dir = directory
            self.copy_dir_var.set(directory)

    def copy_current_sample(self):
        """复制当前样本到目标文件夹"""
        if not self.filtered_samples:
            messagebox.showwarning("警告", "没有可复制的样本")
            return

        # 获取目标文件夹
        target_dir = self.copy_dir_var.get().strip()
        if not target_dir:
            messagebox.showwarning("警告", "请先选择复制目标文件夹")
            return

        if not os.path.exists(target_dir):
            try:
                os.makedirs(target_dir)
            except Exception as e:
                messagebox.showerror("错误", f"无法创建目标文件夹: {e}")
                return

        # 获取当前样本
        current_sample = self.filtered_samples[self.current_index]

        # 构建目标路径：target_dir/commit_id/sample_num/
        commit_target_dir = os.path.join(target_dir, current_sample.commit_id)
        sample_target_dir = os.path.join(commit_target_dir, str(current_sample.sample_num))

        try:
            # 检查是否已经存在
            if os.path.exists(sample_target_dir):
                result = messagebox.askyesno(
                    "确认覆盖",
                    f"样本已存在:\n{sample_target_dir}\n\n是否覆盖？"
                )
                if not result:
                    return
                # 删除已存在的文件夹
                shutil.rmtree(sample_target_dir)

            # 创建commit目录（如果不存在）
            os.makedirs(commit_target_dir, exist_ok=True)

            # 复制样本文件夹
            shutil.copytree(current_sample.sample_path, sample_target_dir)

            # 统计当前commit下已复制的样本数量
            existing_samples = []
            if os.path.exists(commit_target_dir):
                for item in os.listdir(commit_target_dir):
                    if os.path.isdir(os.path.join(commit_target_dir, item)) and item.isdigit():
                        existing_samples.append(int(item))

            existing_samples.sort()
            samples_count = len(existing_samples)

            messagebox.showinfo(
                "复制成功",
                f"样本已复制到:\n{sample_target_dir}\n\n"
                f"当前commit ({current_sample.commit_id}) 下已有 {samples_count} 个样本:\n"
                f"{', '.join(map(str, existing_samples)) if existing_samples else '无'}"
            )

        except Exception as e:
            messagebox.showerror("错误", f"复制样本失败: {e}")

    def run(self):
        """运行应用"""
        self.root.mainloop()


if __name__ == "__main__":
    app = SampleReviewTool()
    app.run()
