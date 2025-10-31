# 🔄 Update Directory Documentation

> **LLM-based Test Update Tool**

This directory is used for **automatically generating test method update suggestions** to adapt outdated test methods to production code changes.

<br>

## 🎯 Core Functionality

This module implements the complete pipeline for **automated test update**, consisting of three core tasks:

#### 1. Environment Validation & Final Dataset Filtering
From the identification stage results, filter out high-quality outdated test samples where **both ground truth label and predicted label are POSITIVE**. Then apply **partial sampling + strict filtering** to configure the actual environment for each sample and perform three-stage validation (pre-change PASS → post-change FAIL/ERROR/outdated → post-fix PASS). Finally, output an experimental dataset validated for environment validity, outdatedness authenticity, and fixability.

#### 2. Test Update Method Comparison
- **Reaccept Baseline Method**: RAG retrieval (based on production function diff similarity) with few-shot learning + execution feedback iteration
- **Our Method**: Multi-source information fusion for context enhancement (identification stage output + error info & error-line dependency analysis + accessible interface change analysis + production function diff, etc.) + execution feedback iteration, demonstrating significantly better performance than the Reaccept baseline.

#### 3. Ablation Study Analysis
Systematically evaluate the independent contribution of each information source to test update quality.

<br>

## 📊 Data Flow & Workflow

### Phase One: Data Preparation (reviewed_data → processed_data)

```
┌─────────────────────────────────────────────────────────────────┐
│  Input Data Sources                                             │
├─────────────────────────────────────────────────────────────────┤
│  1. identification/reviewed_data_final/                         │
│     ├─ Annotated dataset from build_dataset                     │
│     └─ All samples (POSITIVE and NEGATIVE)                      │
│                                                                 │
│  2. identification/identification_results_new/                  │
│     └─ LLM prediction results for each sample                   │
└─────────────────────────┬───────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────────┐
│  Sample Preliminary Filtering (constructing reviewed_data/)     │
├─────────────────────────────────────────────────────────────────┤
│  Filtering Rule: Ground Truth POSITIVE ∩ LLM Predicted POSITIVE │
│                                                                 │
│  Result: reviewed_data/                                         │
│    ├─ <project>/positive_selected/bug_fixing/                   │
│    │   └─ Doubly-confirmed outdated test samples (pre-filtered) │
│    │   └─ NOTE: This is PRE-FILTERED data, before environment   │
│    │             validation. Final dataset is in processed_data/ │
│    └─ Each sample contains:                                     │
│        ├─ old_product.java           (production before)        │
│        ├─ new_product.java           (production after)         │
│        ├─ method_diff_product.diff   (production diff)          │
│        ├─ old_test.java              (test before)              │
│        ├─ new_test.java              (test after)               │
│        ├─ setting.json               (sample metadata)          │
│        └─ ...                                                   │
│                                                                 │
│  Additional Data Source (Merged):                               │
│    └─ reaccept_test_data/ (103 Reaccept benchmark samples)      │
└─────────────────────────┬───────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────────┐
│  Environment Validation & Filtering (main.py - Interactive)     │
├─────────────────────────────────────────────────────────────────┤
│  【Validation Criteria】                                         │
│  ✅ Step 1: Switch to parent_commit (before production change)  │
│      └─ Run old_test → must PASS                                │
│                                                                 │
│  ❌ Step 2: Switch to commit_id + revert test function          │
│      (when commit_id==test_commit_id)                           │
│      (restore/simulate unchanged test after production change)  │
│      └─ Run old_test → must FAIL/ERROR/outdated                 │
│         (prove test is indeed outdated)                         │
│                                                                 │
│  ✅ Step 3: Switch to test_commit_id (after test change)        │
│      └─ Run new_test → must PASS (verify fixability)            │
│                                                                 │
│  【Information Collection】                                      │
│  ├─ Error Message: Test failure stack & error info from Step 2  │
│  ├─ Error Line Number: Locate specific failure code position    │
│  ├─ Dependency Analysis: Using Soot & Sootup                    │
│  │   ├─ Line-level dependency analysis of error lines           │
│  │   └─ Method-level dependency analysis of test function       │
│  ├─ accessible or dependent Interface Change Analysis:          │
│  │   Analyze related interface-level changes at commit_id       │
│  │   └─ Method signatures, parameter types, return values, etc. │
│  └─ Import Analysis: Analyze test file imports                  │
│                                                                 │
│  【Anomaly Sample Filtering】                                    │
│  └─ Filter out anomalous samples like test_old == test_new      │
│     from Reaccept and environment anomalies                     │
└─────────────────────────┬───────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────────┐
│  Output: processed_data/ (Final Experimental Dataset)          │
│  └─ 274 samples after strict environment validation & filtering │
│     (NOTE: This is the final validated dataset, distinct from  │
│      reviewed_data/ which contains pre-filtered samples)        │
└─────────────────────────────────────────────────────────────────┘
```

<br>

### Phase Two: Test Update Generation

```
┌─────────────────────────────────────────────────────────────────┐
│  Input Data: processed_data/ (Validated Final Dataset)           │
│  └─ 274 samples: Final filtered dataset after environment        │
│     validation (distinct from reviewed_data/)                     │
└─────────────────────────┬───────────────────────────────────────┘
                          ↓
┌──────────────────────────────────────────────────────────────────┐
│  Test Update Generation                                          │
├──────────────────────────────────────────────────────────────────┤
│  ├─ main2.py: Reaccept Method (Control Group/Baseline)           │
│  │   ├─ Input: Production function diff                          │
│  │   ├─ Method: RAG retrieval of similar samples + few-shot      │
│  │   └─ Iteration: Execution feedback iteration optimization     │
│  │                                                               │
│  └─ main3.py: Our Method (Experimental Group/Ours)               │
│      ├─ Input: Multi-source information fusion                   │
│      │   ├─ LLM output from identification stage                 │
│      │   ├─ Error info & error-line dependency analysis          │
│      │   ├─ accessible interface change information              │
│      │   └─ Production function diff, etc.                       │
│      └─ Iteration: Execution feedback iteration optimization     │
└────────────────────────┬─────────────────────────────────────────┘
                         ↓
┌──────────────────────────────────────────────────────────────────┐
│  Ablation Studies                                                │
├──────────────────────────────────────────────────────────────────┤
│  ├─ ablation_info.py                                             │
│  │   └─ Remove LLM output from identification stage              │
│  │                                                               │
│  ├─ ablation_error.py                                            │
│  │   └─ Remove error info & error-line dependency analysis       │
│  │                                                               │
│  ├─ ablation_changes.py                                          │
│  │   └─ Remove all interface change information                  │
│  │                                                               │
│  └─ ablation_as_dependency.py                                    │
│      └─ Weaken from accessible interface changes to dependent    │
└────────────────────────┬─────────────────────────────────────────┘
                         ↓
┌──────────────────────────────────────────────────────────────┐
│  Result Output                                               │
│  ├─ results_base/  (Control group update results)            │
│  ├─ results/       (Experimental group update results)       │
│  ├─ result_overview.md                                       │
│  └─ ablation_result_overview.md                              │
└──────────────────────────────────────────────────────────────┘
```

<br>

---

<br>

## 📂 Directory Structure

```
update/
├── main.py                          # Data filtering & info collection (interactive)
├── main2.py                         # Reaccept method (control group)
├── main3.py                         # Our method (experimental group)
│
├── ablation_info.py                 # Ablation: Remove identification LLM output
├── ablation_error.py                # Ablation: Remove error info & dependency
├── ablation_changes.py              # Ablation: Remove all interface changes
├── ablation_as_dependency.py        # Ablation: Weaken accessible to dependent
│
├── sample_config/
│   └── sample_base_info.py          # Sample config (project, commit ID, sample ID)
│
├── llm/
│   ├── test_updater.py              # LLM updater for Reaccept
│   ├── test_updater_v2.py           # LLM updater for our method (multi-info)
│   ├── test_updater_no_*.py         # Updater variants for ablation studies
│   └── rag_for_reaccept/
│       ├── chroma_indexer.py        # RAG vector database indexer
│       ├── chroma_retriever.py      # RAG retriever
│       └── chroma_db/               # Vector DB with Reaccept training data
│
├── utils/
│   ├── sample.py                    # Sample data loading utility
│   ├── environment.py               # Git repo environment manager (checkout, test exec)
│   ├── error_message.py             # Error message extraction utility
│   ├── AST_change_info.py           # Interface change analysis utility
│   ├── identification_message.py    # Identification stage message utility
│   ├── dependency_analysis.py       # Dependent scope interface change analysis
│   ├── accessible_analysis.py       # Accessible scope interface change analysis
│   ├── import_analyzer.py           # Import statement analyzer
│   ├── Soot_line_analysis.py        # Soot line-level dependency analyzer
│   ├── Sootup_method_analysis.py    # Sootup method-level dependency analyzer
│   ├── replace_method.py            # Test method replacement utility
│   ├── logger.py                    # Logging utility
│   └── fetch_commit_AST_changes.py  # Fetch all interface changes for a commit
│
├── Soot-analyzer/                   # Soot static analysis tool (Java)
│   ├── src/                         # Java source code
│   ├── pom.xml                      # Maven configuration
│   ├── target/                      # Build output
│   │   └── code-dependency-analyzer-1.0.0.jar  # Executable jar
│   └── line_analysis.json           # Soot line-level dependency result (example)
│
├── Sootup-analyzer/                 # Sootup static analysis tool (Java)
│   ├── src/                         # Java source code
│   ├── pom.xml                      # Maven configuration
│   ├── target/                      # Build output
│   │   └── method-dependency-analyzer-1.0.0.jar  # Executable jar
│   ├── result/                      # Sootup method-level results with JIMPLE
│   └── command_demo.txt             # Usage example commands
│
├── identification_results/          # Input: Prediction results from identification
├── reviewed_data/                   # Input: GT POSITIVE ∩ LLM POSITIVE samples (pre-filtered)
├── processed_data/                  # Output: Final validated dataset (274 samples after environment validation)
│                                     # NOTE: This is the final experimental dataset, distinct from reviewed_data/
├── repository/                      # Git repository clones
│
├── results_base/                    # Output: Control group (Reaccept) result logs
├── results/                         # Output: Experimental group (ours) result logs
├── result_overview.md               # Experiment results overview (E=error, F=fail, P=pass)
└── ablation_result_overview.md      # Ablation study results overview (E=error, F=fail, P=pass)
```

<br>

---

<br>

## 🔧 Core Module Details

### 1. Data Preparation & Filtering

#### 📄 `main.py` - Interactive Data Filtering

**Function**: Filter and validate samples through semi-automated process, collect necessary auxiliary information.

**Filtering Criteria**:
1. ✅ **Before production change** (parent_commit): Test method execution **PASS**
2. ❌ **After production change + test unchanged** (commit_id, revert test): Test method **FAIL/ERROR** or clearly outdated
3. ✅ **After test change** (test_commit_id): Test method execution **PASS** (verify fixability)

**Collected Information**:

| Information Type | Tool/Source | Purpose |
|-----------------|-------------|---------|
| **Production Diff** | diff_generator | Extract pre/post production method diff (unified diff) |
| **Error Message** | Maven test output | Capture test failure error info and stack trace |
| **Error Line Number** | Stack analysis | Locate specific failure position |
| **Dependency Analysis** | Soot & Sootup | **Soot**: Line-level dependency of error lines<br>**Sootup**: Method-level dependency of test function |
| **Interface Changes** | accessible_analysis<br>dependency_analysis | **accessible**: Interface changes within accessible scope<br>**dependent**: Interface changes within dependent scope<br>(method signatures, parameters, return values, etc.) |
| **Import Analysis** | import_analyzer | Analyze test file import statements |
| **All Interface Changes** | fetch_commit_AST_changes | Get all interface-level changes for the commit (for comparison) |

**Output after Sampling + Environment Validation**:

- `processed_data/` - **Final validated dataset with 274 samples** (including Reaccept test set)
  - This is the **final experimental dataset** after strict three-stage validation
  - **Distinct from `reviewed_data/`**: `reviewed_data/` contains pre-filtered samples, while `processed_data/` contains only samples that passed all environment validation steps
- `utils/commit_AST_changes/` - All interface change info for each sample's commit
- `utils/file_import_changes/` - Import change info and import analysis

<br>

---

<br>

### 2. Sample Configuration Management

#### 📁 `sample_config/sample_base_info.py`

**Function**: Centralized configuration for current experiment sample's basic information.

**Configuration Items**: (Requires manual configuration)

```python
@dataclass
class SAMPLE_BASE_INFO:
    project_name: str      # Project name (e.g., "kafka", "flink")
    commit_id: str         # Production code change commit ID
    sample_id: str         # Sample number
    # ... auto-parse setting.json for more info
```

**Auto-parsed Content** (from `setting.json`):
- `parent_commit_id`: Commit before production change
- `test_commit_id`: Commit after test change
- `test_file_path`: Test file path
- `test_method_name`: Test method name
- `test_package`, `test_classname`: Auto-extracted test class info
- etc.

**Usage**:
- Provide sample basic info for `main.py`, `main2.py`, `main3.py`, etc.
- Avoid hard-coding, facilitate quick sample switching
- Auto-parse sample metadata, simplify configuration

<br>

---

<br>

### 3. Test Update Method Implementation

#### 📄 `main2.py` - Reaccept Method (Control Group / Baseline)

**Core Idea**: RAG (Retrieval Augmented Generation) based few-shot learning.

**Workflow**:

1. **RAG Retrieval**: Retrieve 3 most similar samples from Reaccept training set
   - Use ChromaDB vector database
   - Based on **production function diff** semantic similarity
   - Exclude current sample itself (avoid data leakage)
2. **Build Few-shot Prompt**:
   - 3 retrieved similar samples as examples
   - Each example contains: production diff + old test + new test
3. **LLM Generate Update**: Use `test_updater.py` to generate test update suggestions
4. **Execution Feedback Iteration**: Auto-execute tests, iteratively optimize based on error feedback, max 3 iterations

**Advantage**: Leverage existing successful update cases as reference

**Limitation**: Only relies on production function diff, lacks runtime error and dependency analysis context



#### 📄 `main3.py` - Our Method (Experimental Group / Ours)

**Core Idea**: Context enhancement through multi-source information fusion.

**Information Sources (Four Types)**:
1. **Identification Message** (`identification_message`)
   - LLM judgment and reasoning from identification stage
   - Contains preliminary analysis of test outdatedness
   
2. **Production Function Diff** (`method_diff_product`)
   - Differences between pre/post production methods
   - Provides intuitive code change comparison
   
3. **Error Info & Dependency Analysis** (`error_message` + `dependency_analysis`)
   - Actual runtime test failure stack and error messages
   - Use Soot/Sootup to analyze code dependencies of error lines
   - Precisely locate code positions requiring modification
   
4. **Accessible Interface Change Analysis** (`interface_changes`)
   - Interface-level changes within accessible scope (method signatures, parameter types, return values, etc.)
   - Combined with import change info, standardize available update space

**Workflow**:
1. **Information Collection**: Integrate the above four multi-source types
2. **Build Enhanced Prompt**: Uniformly encode and fuse heterogeneous info sources into prompt
3. **LLM Generate Update**: Use `test_updater_v2.py` to generate test update suggestions
4. **Execution Feedback Iteration**: Auto-execute tests, continuously optimize based on error feedback, max 3 iterations

**Advantages**:
- ✅ Richer contextual information (4 info sources vs Reaccept's 1)
- ✅ Combine static analysis (interface changes) and dynamic feedback (runtime errors)
- ✅ Precise dependency guidance and fix localization (error-line level dependency analysis)

<br>

---

<br>

### 4. Ablation Studies

Systematically remove or weaken different information sources to quantitatively evaluate each component's independent contribution to test update quality.

<br>

#### 📄 `ablation_info.py` - Remove Identification Stage LLM Output

| Item | Description |
|------|-------------|
| **Removed Info** | LLM output from identification stage (preliminary judgment and reasoning on test outdatedness) |
| **Retained Info** | ✅ Production function diff<br>✅ Error info & error-line dependency analysis<br>✅ Accessible interface change info |
| **Experiment Purpose** | Evaluate value of identification stage info for test update |
| **Expected Impact** | Lacking outdatedness analysis guidance may reduce update targeting |

<br>

#### 📄 `ablation_error.py` - Remove Error Info & Error-Line Dependency Analysis

| Item | Description |
|------|-------------|
| **Removed Info** | Initial round error info (runtime error stack)<br>Error-line dependency analysis |
| **Retained Info** | ✅ Identification stage LLM output<br>✅ Production function diff<br>✅ Accessible interface change info |
| **Experiment Purpose** | Evaluate importance of dynamic runtime error info and dependency analysis |
| **Expected Impact** | Lacking specific error localization may struggle with precise failure point fixes |

<br>

#### 📄 `ablation_changes.py` - Remove All Interface Change Info

| Item | Description |
|------|-------------|
| **Removed Info** | All interface change info (interface-level change analysis within accessible scope) |
| **Retained Info** | ✅ Identification stage LLM output<br>✅ Production function diff<br>✅ Error info & error-line dependency analysis |
| **Experiment Purpose** | Evaluate contribution of static interface change analysis |
| **Expected Impact** | Lacking interface change guidance may fail to correctly adapt to new interfaces |

<br>

#### 📄 `ablation_as_dependency.py` - Weaken from Accessible to Dependent Scope

| Item | Description |
|------|-------------|
| **Weakening Operation** | From **accessible scope** interface change info<br>Weaken to **dependent scope** interface change info |
| **Retained Info** | ✅ Identification stage LLM output<br>✅ Production function diff<br>✅ Error info & error-line dependency analysis<br>⚠️ Dependent scope interface changes (weakened version) |
| **Experiment Purpose** | Evaluate impact of accessible vs dependent scope granularity |
| **Expected Impact** | Narrowing interface change scope may miss potentially available interfaces |

<br>

---

<br>

### Ablation Study Comparison Summary

| Ablation Variant | Identification | Production Diff | Error + Dependency | Interface Changes | Description |
|-----------------|----------------|----------------|-------------------|------------------|-------------|
| **Full Method (Ours)** | ✅ | ✅ | ✅ | ✅ accessible | All four info types fused |
| **ablation_info** | ❌ | ✅ | ✅ | ✅ accessible | Remove identification |
| **ablation_error** | ✅ | ✅ | ❌ | ✅ accessible | Remove error & dependency |
| **ablation_changes** | ✅ | ✅ | ✅ | ❌ | Remove interface changes |
| **ablation_as_dependency** | ✅ | ✅ | ✅ | ⚠️ dependent | Weaken interface scope |
| **Reaccept (Control)** | ❌ | ✅ | ❌ | ❌ | Only production diff |

<br>

---

<br>

## 🛠️ Auxiliary Tool Description

### Static Analysis Tools

#### 📁 `Soot-analyzer/` - Line-Level Dependency Analysis

**Function**: Soot framework-based Java code **line-level** dependency analysis tool.

**Analysis Capabilities**:
- Line-level code dependency relationships (precise to code lines)
- Data flow analysis
- Control flow analysis

**Output**:
- `line_analysis.json` - Error-line dependency analysis result example
- Executable jar: `code-dependency-analyzer-1.0.0.jar`

**Use Cases**:
- Analyze code dependencies of error lines in test methods
- Precisely locate code positions requiring modification

<br>

#### 📁 `Sootup-analyzer/` - Method-Level Dependency Analysis

**Function**: Sootup framework-based Java code **method-level** dependency analysis tool.

**Analysis Capabilities**:
- Method call graph analysis
- Method-level dependency relationships of test functions within repository

**Output**:
- `result/<project>/<commit>/<sample>/` - Method-level dependency analysis results
- Executable jar: `method-dependency-analyzer-1.0.0.jar`
- `command_demo.txt` - Usage example commands

**Use Cases**:
- Analyze which other methods in the repository a test function calls
- Build method call relationship graphs

<br>

### Utility Classes (`utils/`)

#### Core Utility Modules

| Module | Function |
|--------|----------|
| `sample.py` | Sample data loading utility |
| `environment.py` | Git repository environment manager (checkout, reset, test execution) |
| `error_message.py` | Error message extraction utility |
| `AST_change_info.py` | Interface change info analysis utility |
| `identification_message.py` | Identification stage message utility |
| `dependency_analysis.py` | Dependent scope interface change analysis script |
| `accessible_analysis.py` | Accessible scope interface change analysis script |
| `import_analyzer.py` | Import statement analysis tool |
| `Soot_line_analysis.py` | Soot line-level dependency analysis tool |
| `Sootup_method_analysis.py` | Sootup method-level dependency analysis tool |
| `replace_method.py` | Test method replacement utility |
| `logger.py` | Logging utility |
| `fetch_commit_AST_changes.py` | Fetch all interface changes for a commit |

<br>

---

<br>

## 🚀 Usage Examples

### 1. Configure Sample Information

Edit `sample_config/sample_base_info.py`:

```python
@dataclass
class SAMPLE_BASE_INFO:
    project_name: str = "kafka"
    commit_id: str = "abc123..."
    sample_id: str = "1"
```

<br>

### 2. Run Data Filtering (Interactive)

```bash
python main.py
```

**Interactive Process**:
1. System will auto-checkout to different commit states
2. Prompt you to execute tests and observe results
3. Manually confirm / use automated methods in environment class to confirm test function status at each stage
4. Collect error info and dependency analysis, etc.

<br>

### 3. Run Control Group Experiment (Reaccept)

```bash
python main2.py
```

**Automated Process**:
1. Load sample data
2. RAG retrieve similar samples
3. Generate test update suggestions
4. Execute validation, feedback loop
5. Save results to `results_base/`

<br>

### 4. Run Experimental Group (Our Method)

```bash
python main3.py
```

**Automated Process**:
1. Load sample data
2. Integrate multi-source information
3. Generate test update suggestions
4. Execute validation, feedback loop
5. Save results to `results/`

<br>

### 5. Run Ablation Studies

```bash
# Remove identification message
python ablation_info.py

# Remove error message
python ablation_error.py

# Remove AST changes
python ablation_changes.py

# Remove dependency analysis
python ablation_as_dependency.py
```

<br>

---

<br>

### Results Overview

#### `result_overview.md`

Statistics of experimental group (ours) vs control group overall performance, intuitive comparison (E=error, F=fail, P=pass)

<br>

#### `ablation_result_overview.md`

Comparison of ablation study effects:
- Full method vs various ablation variants
- Intuitive contribution metrics for each info source
- Performance degradation analysis

