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
    """Sample information"""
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
    """Sample Review Tool"""

    def __init__(self):
        self.root = tk.Tk()
        self.root.title("RegFuncMiner")
        self.root.geometry("1200x800")

        # Data
        self.base_dir = ""
        self.all_samples = []
        self.filtered_samples = []
        self.current_index = 0
        self.not_found_marker = "// Method not found in this version"

        # Review records
        self.review_results = {}  # {sample_path: {"rating": str, "notes": str}}
        self.review_file = "review_results.json"

        # Copy target directory
        self.copy_target_dir = ""

        self.setup_ui()
        self.load_review_results()

    def set_code_font(self, widget):
        font_family = "JetBrains Mono"
        try:
            code_font = tkfont.Font(family="微软雅黑", size=14)
        except:
            try:
                code_font = tkfont.Font(family="Fira Code", size=11)
            except:
                code_font = tkfont.Font(family="Courier", size=11)
        widget.configure(font=code_font)

    def set_info_font(self, widget):
        try:
            info_font = tkfont.Font(family="微软雅黑", size=11)
        except:
            info_font = tkfont.Font(family="Times", size=11)
        widget.configure(font=info_font)

    def setup_ui(self):
        """Setup UI interface"""
        main_frame = ttk.Frame(self.root)
        main_frame.pack(fill=tk.BOTH, expand=True, padx=10, pady=10)

        self.setup_control_panel(main_frame)

        # Use PanedWindow to vertically split content area and review area
        main_pane = ttk.PanedWindow(main_frame, orient=tk.VERTICAL)
        main_pane.pack(fill=tk.BOTH, expand=True)

        # Middle content area (tabs)
        content_frame = ttk.Frame(main_pane)
        self.setup_content_area(content_frame)
        main_pane.add(content_frame, weight=30)  # Higher weight = more space

        # Bottom review area
        review_frame = ttk.Frame(main_pane)
        self.setup_review_panel(review_frame)
        main_pane.add(review_frame, weight=1)  # Lower weight = less space

    def setup_control_panel(self, parent):
        """Setup control panel"""
        control_frame = ttk.LabelFrame(parent, text="Control Panel", padding=10)
        control_frame.pack(fill=tk.X, pady=(0, 10))

        # First row: directory selection and statistics
        row1 = ttk.Frame(control_frame)
        row1.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(row1, text="Data Directory:").pack(side=tk.LEFT)
        self.dir_var = tk.StringVar()
        dir_entry = ttk.Entry(row1, textvariable=self.dir_var, width=50)
        dir_entry.pack(side=tk.LEFT, padx=(5, 10))

        ttk.Button(row1, text="Select Directory", command=self.select_directory).pack(side=tk.LEFT, padx=(0, 10))
        ttk.Button(row1, text="Load Data", command=self.load_data).pack(side=tk.LEFT, padx=(0, 20))

        self.stats_label = ttk.Label(row1, text="No data loaded")
        self.stats_label.pack(side=tk.LEFT)

        # Second row: combination type filtering
        row2 = ttk.Frame(control_frame)
        row2.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(row2, text="Combination Type Filter:").pack(side=tk.LEFT)
        self.combination_var = tk.StringVar()
        self.combination_combo = ttk.Combobox(row2, textvariable=self.combination_var, width=30, state="readonly")
        self.combination_combo.pack(side=tk.LEFT, padx=(5, 10))
        self.combination_combo.bind("<<ComboboxSelected>>", self.filter_samples)

        ttk.Button(row2, text="Filter", command=self.filter_samples).pack(side=tk.LEFT, padx=(0, 20))

        self.filter_stats_label = ttk.Label(row2, text="")
        self.filter_stats_label.pack(side=tk.LEFT)

        # Third row: navigation controls
        row3 = ttk.Frame(control_frame)
        row3.pack(fill=tk.X)

        ttk.Button(row3, text="⏮ First", command=self.goto_first).pack(side=tk.LEFT, padx=(0, 5))
        ttk.Button(row3, text="⏪ Previous", command=self.goto_previous).pack(side=tk.LEFT, padx=(0, 5))

        self.current_label = ttk.Label(row3, text="0/0")
        self.current_label.pack(side=tk.LEFT, padx=10)

        ttk.Button(row3, text="Next ⏩", command=self.goto_next).pack(side=tk.LEFT, padx=(5, 0))
        ttk.Button(row3, text="Last ⏭", command=self.goto_last).pack(side=tk.LEFT, padx=(5, 20))

        # Jump to specific sample
        ttk.Label(row3, text="Go to:").pack(side=tk.LEFT, padx=(20, 5))
        self.goto_var = tk.StringVar()
        goto_entry = ttk.Entry(row3, textvariable=self.goto_var, width=8)
        goto_entry.pack(side=tk.LEFT, padx=(0, 5))
        ttk.Button(row3, text="Go", command=self.goto_index).pack(side=tk.LEFT)

    def setup_content_area(self, parent):
        """Setup content display area"""
        content_frame = ttk.LabelFrame(parent, text="Sample Content", padding=10)
        content_frame.pack(fill=tk.BOTH, expand=True, pady=(0, 10))

        # Create notebook widget (tabs)
        self.notebook = ttk.Notebook(content_frame)
        self.notebook.pack(fill=tk.BOTH, expand=True)

        # Overview tab
        self.setup_overview_tab()

        # Production method tab
        self.setup_production_tab()

        # Test method tab
        self.setup_test_tab()

        # Metadata tab
        self.setup_metadata_tab()

    def setup_overview_tab(self):
        """Setup overview tab"""
        overview_frame = ttk.Frame(self.notebook)
        self.notebook.add(overview_frame, text="📋 Overview")

        # Sample basic information
        info_frame = ttk.LabelFrame(overview_frame, text="Sample Information", padding=10)
        info_frame.pack(fill=tk.X, pady=(0, 10))

        self.sample_info_text = scrolledtext.ScrolledText(info_frame, height=8, wrap=tk.WORD)
        self.sample_info_text.pack(fill=tk.BOTH, expand=True)
        self.set_info_font(self.sample_info_text)

        # Change summary
        summary_frame = ttk.LabelFrame(overview_frame, text="Change Summary", padding=10)
        summary_frame.pack(fill=tk.BOTH, expand=True)

        self.summary_text = scrolledtext.ScrolledText(summary_frame, height=10, wrap=tk.WORD)
        self.summary_text.pack(fill=tk.BOTH, expand=True)
        self.set_info_font(self.summary_text)

    def setup_production_tab(self):
        """Setup production method tab"""
        prod_frame = ttk.Frame(self.notebook)
        self.notebook.add(prod_frame, text="🏭 Production Method")

        # Create split window
        prod_paned = ttk.PanedWindow(prod_frame, orient=tk.HORIZONTAL)
        prod_paned.pack(fill=tk.BOTH, expand=True)

        # Old version
        old_frame = ttk.LabelFrame(prod_paned, text="Old Version (old_product.java)", padding=5)
        self.prod_old_text = scrolledtext.ScrolledText(old_frame, wrap=tk.NONE)
        self.prod_old_text.pack(fill=tk.BOTH, expand=True)
        self.set_code_font(self.prod_old_text)
        prod_paned.add(old_frame)

        # New version
        new_frame = ttk.LabelFrame(prod_paned, text="New Version (new_product.java)", padding=5)
        self.prod_new_text = scrolledtext.ScrolledText(new_frame, wrap=tk.NONE)
        self.prod_new_text.pack(fill=tk.BOTH, expand=True)
        self.set_code_font(self.prod_new_text)
        prod_paned.add(new_frame)

    def setup_test_tab(self):
        """Setup test method tab"""
        test_frame = ttk.Frame(self.notebook)
        self.notebook.add(test_frame, text="🧪 Test Method")

        # Create split window
        test_paned = ttk.PanedWindow(test_frame, orient=tk.HORIZONTAL)
        test_paned.pack(fill=tk.BOTH, expand=True)

        # Old version
        old_frame = ttk.LabelFrame(test_paned, text="Old Version (old_test.java)", padding=5)
        self.test_old_text = scrolledtext.ScrolledText(old_frame, wrap=tk.NONE)
        self.test_old_text.pack(fill=tk.BOTH, expand=True)
        self.set_code_font(self.test_old_text)
        test_paned.add(old_frame)

        # New version
        new_frame = ttk.LabelFrame(test_paned, text="New Version (new_test.java)", padding=5)
        self.test_new_text = scrolledtext.ScrolledText(new_frame, wrap=tk.NONE)
        self.test_new_text.pack(fill=tk.BOTH, expand=True)
        self.set_code_font(self.test_new_text)
        test_paned.add(new_frame)

    def setup_metadata_tab(self):
        """Setup metadata tab"""
        meta_frame = ttk.Frame(self.notebook)
        self.notebook.add(meta_frame, text="📊 Metadata")

        # GitHub links area
        links_frame = ttk.LabelFrame(meta_frame, text="GitHub Links", padding=10)
        links_frame.pack(fill=tk.X, pady=(0, 10))

        self.setup_github_links(links_frame)

        # Detailed metadata
        details_frame = ttk.LabelFrame(meta_frame, text="Detailed Information", padding=10)
        details_frame.pack(fill=tk.BOTH, expand=True)

        self.metadata_text = scrolledtext.ScrolledText(details_frame, wrap=tk.WORD)
        self.metadata_text.pack(fill=tk.BOTH, expand=True)
        self.set_info_font(self.metadata_text)

    def setup_github_links(self, parent):
        """Setup GitHub link buttons"""
        # First row: commit and diff links
        row1 = ttk.Frame(parent)
        row1.pack(fill=tk.X, pady=(0, 5))

        self.commit_btn = ttk.Button(row1, text="🔗 View Commit", command=self.open_commit_url)
        self.commit_btn.pack(side=tk.LEFT, padx=(0, 10))

        self.diff_btn = ttk.Button(row1, text="🔍 View Diff", command=self.open_diff_url)
        self.diff_btn.pack(side=tk.LEFT)

        # Second row: production method links
        row2 = ttk.Frame(parent)
        row2.pack(fill=tk.X, pady=(0, 5))

        ttk.Label(row2, text="Production Method:").pack(side=tk.LEFT)
        self.prod_old_btn = ttk.Button(row2, text="Old Version", command=self.open_prod_old_url)
        self.prod_old_btn.pack(side=tk.LEFT, padx=(10, 5))

        self.prod_new_btn = ttk.Button(row2, text="New Version", command=self.open_prod_new_url)
        self.prod_new_btn.pack(side=tk.LEFT)

        # Third row: test method links
        row3 = ttk.Frame(parent)
        row3.pack(fill=tk.X)

        ttk.Label(row3, text="Test Method:").pack(side=tk.LEFT)
        self.test_old_btn = ttk.Button(row3, text="Old Version", command=self.open_test_old_url)
        self.test_old_btn.pack(side=tk.LEFT, padx=(10, 5))

        self.test_new_btn = ttk.Button(row3, text="New Version", command=self.open_test_new_url)
        self.test_new_btn.pack(side=tk.LEFT)

    def setup_review_panel(self, parent):
        """Setup review panel"""
        review_frame = ttk.LabelFrame(parent, text="Sample Review", padding=10)
        review_frame.pack(fill=tk.X)

        # Rating selection
        rating_frame = ttk.Frame(review_frame)
        rating_frame.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(rating_frame, text="Rating:").pack(side=tk.LEFT)

        self.rating_var = tk.StringVar()
        ratings = [
            ("✅ Excellent - Accurate match", "excellent"),
            ("👍 Good - Basically accurate", "good"),
            ("⚠️ Fair - Needs improvement", "fair"),
            ("❌ Poor - Incorrect match", "poor"),
            ("❓ Needs further confirmation", "uncertain")
        ]

        for text, value in ratings:
            ttk.Radiobutton(rating_frame, text=text, variable=self.rating_var,
                            value=value).pack(side=tk.LEFT, padx=(10, 0))

        # Notes input
        notes_frame = ttk.Frame(review_frame)
        notes_frame.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(notes_frame, text="Notes:").pack(side=tk.LEFT)
        self.notes_var = tk.StringVar()
        notes_entry = ttk.Entry(notes_frame, textvariable=self.notes_var, width=80)
        notes_entry.pack(side=tk.LEFT, padx=(10, 0), fill=tk.X, expand=True)

        # Copy target folder setting
        copy_frame = ttk.Frame(review_frame)
        copy_frame.pack(fill=tk.X, pady=(0, 10))

        ttk.Label(copy_frame, text="Copy Target:").pack(side=tk.LEFT)
        self.copy_dir_var = tk.StringVar(value=self.copy_target_dir)
        copy_entry = ttk.Entry(copy_frame, textvariable=self.copy_dir_var, width=50)
        copy_entry.pack(side=tk.LEFT, padx=(10, 5))

        ttk.Button(copy_frame, text="Select Folder", command=self.select_copy_target).pack(side=tk.LEFT)

        # Action buttons
        action_frame = ttk.Frame(review_frame)
        action_frame.pack(fill=tk.X)

        ttk.Button(action_frame, text="💾 Save Review", command=self.save_review).pack(side=tk.LEFT, padx=(0, 10))
        ttk.Button(action_frame, text="📁 Copy Sample", command=self.copy_current_sample).pack(side=tk.LEFT, padx=(0, 10))
        ttk.Button(action_frame, text="📋 Export Results", command=self.export_reviews).pack(side=tk.LEFT, padx=(0, 10))
        ttk.Button(action_frame, text="📊 View Statistics", command=self.show_review_stats).pack(side=tk.LEFT, padx=(0, 20))

        # Quick navigation button
        ttk.Button(action_frame, text="⏭ Save and Next", command=self.save_and_next).pack(side=tk.RIGHT)

    def select_directory(self):
        """Select data directory"""
        directory = filedialog.askdirectory(title="Select Method Pair Data Directory")
        if directory:
            self.dir_var.set(directory)

    def load_data(self):
        """Load data"""
        base_dir = self.dir_var.get()
        if not base_dir or not os.path.exists(base_dir):
            messagebox.showerror("Error", "Please select a valid data directory first")
            return

        self.base_dir = base_dir
        self.all_samples = []

        try:
            # Scan all samples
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

            # Count combination types
            combination_counts = {}
            for sample in self.all_samples:
                combo = sample.combination_type
                combination_counts[combo] = combination_counts.get(combo, 0) + 1

            # Update UI
            combinations = ["All"] + sorted(combination_counts.keys())
            self.combination_combo['values'] = combinations
            self.combination_var.set("All")

            self.stats_label.config(
                text=f"Loaded: {len(self.all_samples)} samples, {len(combination_counts)} combination types")

            # Initially display all samples
            self.filtered_samples = self.all_samples[:]
            self.current_index = 0
            self.update_display()

        except Exception as e:
            messagebox.showerror("Error", f"Failed to load data: {e}")

    def load_sample(self, commit_id: str, sample_num: int, sample_path: str) -> Optional[SampleInfo]:
        """Load single sample"""
        try:
            # Read four Java files
            prod_old = self.read_file_safe(os.path.join(sample_path, "old_product.java"))
            prod_new = self.read_file_safe(os.path.join(sample_path, "new_product.java"))
            test_old = self.read_file_safe(os.path.join(sample_path, "old_test.java"))
            test_new = self.read_file_safe(os.path.join(sample_path, "new_test.java"))

            # Read setting.json
            setting_path = os.path.join(sample_path, "setting.json")
            setting_data = {}
            if os.path.exists(setting_path):
                with open(setting_path, 'r', encoding='utf-8') as f:
                    setting_data = json.load(f)

            # Calculate combination type
            combination_type = self.determine_combination_type(prod_old, prod_new, test_old, test_new)
            if "negative" in sample_path:
                combination_type = combination_type.split("|")[0] + "|Test:unchanged"

            # Extract GitHub links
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
            print(f"Failed to load sample {sample_path}: {e}")
            return None

    def read_file_safe(self, file_path: str) -> str:
        """Safely read file"""
        if not os.path.exists(file_path):
            return "// File does not exist"

        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                return f.read()
        except UnicodeDecodeError:
            try:
                with open(file_path, 'r', encoding='gbk') as f:
                    return f.read()
            except:
                return "// File read failed"
        except:
            return "// File read failed"

    def determine_combination_type(self, prod_old: str, prod_new: str, test_old: str, test_new: str) -> str:
        """Determine combination type"""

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
        """Filter samples"""
        selected_combination = self.combination_var.get()

        if selected_combination == "All":
            self.filtered_samples = self.all_samples[:]
        else:
            self.filtered_samples = [s for s in self.all_samples if s.combination_type == selected_combination]

        self.current_index = 0
        self.filter_stats_label.config(text=f"Filter Result: {len(self.filtered_samples)} samples")
        self.update_display()

    def update_display(self):
        """Update display"""
        if not self.filtered_samples:
            self.clear_display()
            self.current_label.config(text="0/0")
            return

        # Update current position display
        self.current_label.config(text=f"{self.current_index + 1}/{len(self.filtered_samples)}")

        # Get current sample
        current_sample = self.filtered_samples[self.current_index]

        # Update overview
        self.update_overview(current_sample)

        # Highlight diff display production method
        self.highlight_diff_lines(self.prod_old_text, current_sample.prod_new_content, current_sample.prod_old_content)
        self.highlight_diff_lines(self.prod_new_text, current_sample.prod_old_content, current_sample.prod_new_content)
        # Highlight diff display test method
        self.highlight_diff_lines(self.test_old_text, current_sample.test_new_content, current_sample.test_old_content)
        self.highlight_diff_lines(self.test_new_text, current_sample.test_old_content, current_sample.test_new_content)

        # Update metadata
        self.update_metadata(current_sample)

        # Load existing review results
        self.load_current_review()

    def highlight_diff_lines(self, widget, old_content, new_content):
        """Highlight changed lines in ScrolledText"""
        widget.config(state=tk.NORMAL)
        widget.delete(1.0, tk.END)
        widget.tag_config("changed", background="#fff7b2")  # Soft yellow
        widget.tag_config("not_found", background="#ffcccc", foreground="#cc0000")  # Original special marker

        # Special highlighting for empty or not found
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
                # Deleted lines are not in new content, don't display
                pass
        widget.config(state=tk.DISABLED)

    def update_overview(self, sample: SampleInfo):
        """Update overview information"""
        # Basic information
        info_text = f"""Sample Information:
Commit ID: {sample.commit_id}
Sample Number: {sample.sample_num}
Combination Type: {sample.combination_type}
Match Score: {sample.match_score if sample.match_score is not None else "N/A"}
Sample Path: {sample.sample_path}

Method Information:
Production Method: {sample.setting_data.get('prod_method_name', 'N/A')}
Test Method: {sample.setting_data.get('test_method_name', 'N/A')}
Match Reason: {sample.setting_data.get('match_reason', 'N/A')}
"""

        self.update_text_widget(self.sample_info_text, info_text)

        # Change summary
        summary_text = self.generate_change_summary(sample)
        self.update_text_widget(self.summary_text, summary_text)

    def generate_change_summary(self, sample: SampleInfo) -> str:
        """Generate change summary"""

        def analyze_content(old_content: str, new_content: str, type_name: str) -> str:
            old_not_found = old_content.strip() == self.not_found_marker
            new_not_found = new_content.strip() == self.not_found_marker

            if old_not_found and new_not_found:
                return f"{type_name}: Both versions do not exist"
            elif old_not_found:
                return f"{type_name}: Added (did not exist before)"
            elif new_not_found:
                return f"{type_name}: Removed (does not exist now)"
            elif old_content.strip() == new_content.strip():
                return f"{type_name}: Unchanged (content identical)"
            else:
                old_lines = len(old_content.split('\n'))
                new_lines = len(new_content.split('\n'))
                return f"{type_name}: Modified (from {old_lines} lines -> {new_lines} lines)"

        prod_summary = analyze_content(sample.prod_old_content, sample.prod_new_content, "Production Method")
        test_summary = analyze_content(sample.test_old_content, sample.test_new_content, "Test Method")

        return f"""Change Analysis:

{prod_summary}

{test_summary}

Detailed Changes:
- Production File: {sample.setting_data.get('prod_file_path', 'N/A')}
- Test File: {sample.setting_data.get('test_file_path', 'N/A')}
"""

    def update_metadata(self, sample: SampleInfo):
        """Update metadata display"""
        metadata_text = json.dumps(sample.setting_data, indent=2, ensure_ascii=False)
        self.update_text_widget(self.metadata_text, metadata_text)

    def update_text_widget(self, widget, content: str):
        """Update text widget content"""
        widget.config(state=tk.NORMAL)
        widget.delete(1.0, tk.END)
        widget.insert(1.0, content)
        widget.config(state=tk.DISABLED)
        # Special content auto highlighting
        if content.strip() == self.not_found_marker:
            widget.tag_add("not_found", 1.0, tk.END)
            widget.tag_config("not_found", background="#ffcccc", foreground="#cc0000")

    def clear_display(self):
        """Clear display"""
        for widget in [self.sample_info_text, self.summary_text,
                       self.prod_old_text, self.prod_new_text,
                       self.test_old_text, self.test_new_text,
                       self.metadata_text]:
            widget.config(state=tk.NORMAL)
            widget.delete(1.0, tk.END)
            widget.config(state=tk.DISABLED)

    # Navigation methods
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
            index = int(self.goto_var.get()) - 1  # User input is 1-based
            if 0 <= index < len(self.filtered_samples):
                self.current_index = index
                self.update_display()
                self.goto_var.set("")
            else:
                messagebox.showerror("Error", f"Index out of range (1-{len(self.filtered_samples)})")
        except ValueError:
            messagebox.showerror("Error", "Please enter a valid number")

    # GitHub link methods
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
        """Open URL"""
        if not self.filtered_samples:
            return

        current_sample = self.filtered_samples[self.current_index]
        url = current_sample.github_urls.get(url_key, '')

        if url:
            webbrowser.open(url)
        else:
            messagebox.showwarning("Warning", f"No {url_key} link found")

    # Review related methods
    def load_current_review(self):
        """Load current sample's review results"""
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
        """Save current sample's review results"""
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
            'timestamp': datetime.now().isoformat()
        }

        # Save to file
        self.save_review_results()
        messagebox.showinfo("Success", "Review results saved")

    def save_and_next(self):
        """Save and go to next"""
        self.save_review()
        self.goto_next()

    def load_review_results(self):
        """Load review results"""
        try:
            if os.path.exists(self.review_file):
                with open(self.review_file, 'r', encoding='utf-8') as f:
                    self.review_results = json.load(f)
        except Exception as e:
            print(f"Failed to load review results: {e}")
            self.review_results = {}

    def save_review_results(self):
        """Save review results to file"""
        try:
            with open(self.review_file, 'w', encoding='utf-8') as f:
                json.dump(self.review_results, f, indent=2, ensure_ascii=False)
        except Exception as e:
            print(f"Failed to save review results: {e}")

    def export_reviews(self):
        """Export review results"""
        if not self.review_results:
            messagebox.showwarning("Warning", "No review results to export")
            return

        file_path = filedialog.asksaveasfilename(
            title="Export Review Results",
            defaultextension=".json",
            filetypes=[("JSON files", "*.json"), ("All files", "*.*")]
        )

        if file_path:
            try:
                with open(file_path, 'w', encoding='utf-8') as f:
                    json.dump(self.review_results, f, indent=2, ensure_ascii=False)
                messagebox.showinfo("Success", f"Review results exported to: {file_path}")
            except Exception as e:
                messagebox.showerror("Error", f"Export failed: {e}")

    def show_review_stats(self):
        """Show review statistics"""
        if not self.review_results:
            messagebox.showwarning("Warning", "No review results")
            return

        # Count each rating
        rating_counts = {}
        for review in self.review_results.values():
            rating = review.get('rating', 'unknown')
            rating_counts[rating] = rating_counts.get(rating, 0) + 1

        # Create statistics window
        stats_window = tk.Toplevel(self.root)
        stats_window.title("Review Statistics")
        stats_window.geometry("400x300")

        stats_text = scrolledtext.ScrolledText(stats_window, wrap=tk.WORD)
        stats_text.pack(fill=tk.BOTH, expand=True, padx=10, pady=10)
        self.set_info_font(stats_text)

        # Generate statistics report
        total_reviewed = len(self.review_results)
        total_samples = len(self.all_samples)
        progress = (total_reviewed / total_samples * 100) if total_samples > 0 else 0

        report = f"""Review Progress Statistics
================
Total Samples: {total_samples}
Reviewed: {total_reviewed}
Completion: {progress:.1f}%

Rating Distribution:
"""

        rating_names = {
            'excellent': '✅ Excellent',
            'good': '👍 Good',
            'fair': '⚠️ Fair',
            'poor': '❌ Poor',
            'uncertain': '❓ Needs Confirmation'
        }

        for rating, count in sorted(rating_counts.items()):
            name = rating_names.get(rating, rating)
            percentage = (count / total_reviewed * 100) if total_reviewed > 0 else 0
            report += f"{name}: {count} ({percentage:.1f}%)\n"

        stats_text.insert(1.0, report)
        stats_text.config(state=tk.DISABLED)

    def select_copy_target(self):
        """Select copy target folder"""
        directory = filedialog.askdirectory(title="Select Copy Target Folder")
        if directory:
            self.copy_target_dir = directory
            self.copy_dir_var.set(directory)

    def copy_current_sample(self):
        """Copy current sample to target folder"""
        if not self.filtered_samples:
            messagebox.showwarning("Warning", "No sample to copy")
            return

        # Get target folder
        target_dir = self.copy_dir_var.get().strip()
        if not target_dir:
            messagebox.showwarning("Warning", "Please select copy target folder first")
            return

        if not os.path.exists(target_dir):
            try:
                os.makedirs(target_dir)
            except Exception as e:
                messagebox.showerror("Error", f"Cannot create target folder: {e}")
                return

        # Get current sample
        current_sample = self.filtered_samples[self.current_index]

        # Build target path: target_dir/commit_id/sample_num/
        commit_target_dir = os.path.join(target_dir, current_sample.commit_id)
        sample_target_dir = os.path.join(commit_target_dir, str(current_sample.sample_num))

        try:
            # Check if already exists
            if os.path.exists(sample_target_dir):
                result = messagebox.askyesno(
                    "Confirm Overwrite",
                    f"Sample already exists:\n{sample_target_dir}\n\nOverwrite?"
                )
                if not result:
                    return
                # Delete existing folder
                shutil.rmtree(sample_target_dir)

            # Create commit directory (if not exists)
            os.makedirs(commit_target_dir, exist_ok=True)

            # Copy sample folder
            shutil.copytree(current_sample.sample_path, sample_target_dir)

            # Count existing copied samples under current commit
            existing_samples = []
            if os.path.exists(commit_target_dir):
                for item in os.listdir(commit_target_dir):
                    if os.path.isdir(os.path.join(commit_target_dir, item)) and item.isdigit():
                        existing_samples.append(int(item))

            existing_samples.sort()
            samples_count = len(existing_samples)

            messagebox.showinfo(
                "Copy Successful",
                f"Sample copied to:\n{sample_target_dir}\n\n"
                f"Current commit ({current_sample.commit_id}) now has {samples_count} samples:\n"
                f"{', '.join(map(str, existing_samples)) if existing_samples else 'None'}"
            )

        except Exception as e:
            messagebox.showerror("Error", f"Failed to copy sample: {e}")

    def run(self):
        """Run application"""
        self.root.mainloop()


if __name__ == "__main__":
    app = SampleReviewTool()
    app.run()