# 📋 Identification

> **LLM-based Test Outdatedness Identification Tool**

This directory is designed to **automatically identify whether test methods have become outdated due to production code changes**, leveraging large language models to analyze the impact of production code changes on test code.

<br>

## 🎯 Core Functionality

Using LLMs (e.g., GPT-4, DeepSeek) to analyze the following scenario:

- Given **production method changes**
- Given the corresponding **test method** (test_func)

**Task**: Determine whether the test method needs modification to adapt to the production code changes.

<br>

## 📊 Workflow

```
┌──────────────────────────────────────────────────────────────┐
│  Input Data Source                                           │
│  /reviewed_data_final/  (from build_dataset)                 │
│    ├── old_product.java                                      │
│    ├── new_product.java                                      │
│    └── old_test.java                                         │
└────────────────────────┬─────────────────────────────────────┘
                         ↓
┌──────────────────────────────────────────────────────────────┐
│  Batch Processing                                            │
│  batch_identification.py / batch_identification_new.py       │
│    ├── Read all samples                                      │
│    ├── Construct input data structures                       │
│    └── Invoke LLM analysis chain                             │
└────────────────────────┬─────────────────────────────────────┘
                         ↓
┌──────────────────────────────────────────────────────────────┐
│  LLM Analysis Chain                                          │
│  core/chains.py                                              │
│    ├── Fill prompt template                                  │
│    ├── Invoke LLM inference                                  │
│    └── Parse structured output                               │
└────────────────────────┬─────────────────────────────────────┘
                         ↓
┌──────────────────────────────────────────────────────────────┐
│  Output Results                                              │
│  identification_results_base/ | identification_results_new/  │
│    ├── <project>_results.csv    (results & reasoning)        │
│    └── <project>_results.json   (complete structured data)   │
└──────────────────────────────────────────────────────────────┘
```

<br>

---

<br>

## 📂 Directory Structure

```
identification/
├── batch_identification.py          # Batch identification (baseline/control)
├── batch_identification_new.py      # Enhanced batch identification (ours)
├── get_aligned_field.py             # Field alignment extraction tool
│
├── config/
│   └── settings.py                  # Configuration (API keys, model selection)
│
├── core/
│   ├── chains.py                    # Control group LLM chain
│   ├── chains_new.py                # Experimental group LLM chain
│   ├── schema.py                    # Data schema definitions
│   └── eval_parser.py               # Output parser
│
├── llm/
│   ├── openai_llm.py                # OpenAI interface
│   └── deepseek_llm.py              # DeepSeek interface
│
├── prompts/
│   ├── test_outdated_prompt.txt     # Basic prompt template
│   ├── test_outdated_prompt_new.txt # Enhanced prompt template
│   └── *_backup.txt                 # Backup versions
│
├── reviewed_data_final/             # Input: dataset from build_dataset
│   ├── biojava/
│   ├── cactoos/
│   └── ...
│
├── identification_results_base/     # Output: baseline results
│   ├── biojava/
│   │   ├── biojava_results.csv
│   │   └── biojava_results.json
│   └── ...
│
└── identification_results_new/      # Output: enhanced results
    └── ...
```

<br>

---

<br>

## 🔧 Core Module Description

### 1. Batch Processing Scripts

#### 📄 `batch_identification.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Baseline batch identification tool |
| **Input** | Production code before/after changes + test method |
| **Process** | Iterate all samples → Construct input → LLM analysis → Save results |
| **Output** | Identification results in CSV and JSON formats |

<br>

#### 📄 `batch_identification_new.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Enhanced batch identification tool |
| **New Feature** | Includes **field alignment information** as additional context |
| **Advantage** | Provides richer code dependency relationships, improving accuracy |
| **Use Case** | Complex changes requiring field dependency analysis |

<br>

#### 📄 `get_aligned_field.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Extract field alignment information from Git repositories |
| **Mechanism** | Uses `git show` to fetch file content at specific commits, parses Java AST |
| **Extracts** | Fields used in production and test classes and their relationships |
| **Usage** | Provides field dependency context for `batch_identification_new.py` |

<br>

---

<br>

## 📊 Output Format

### CSV Format (`<project>_results.csv`)

| Column | Description |
|--------|-------------|
| `commit` | Commit hash |
| `sample_id` | Sample ID |
| `label` | Manual annotation label (POSITIVE/NEGATIVE) |
| `needs_update` | LLM judgment: whether modification needed (True/False) |
| `reason` | Detailed reasoning provided by LLM |
| `prod_before_path` | Production code path before change |
| `prod_after_path` | Production code path after change |
| `test_path` | Test method path |

<br>

### JSON Format (`<project>_results.json`)

Complete structured data including all fields and metadata for subsequent analysis.

```json
[
  {
    "commit": "abc123...",
    "sample_id": "1",
    "label": "POSITIVE",
    "needs_update": true,
    "reason": "Method signature changed, parameter type changed from String to List, test method requires corresponding adjustment...",
    "prod_before_path": "...",
    "prod_after_path": "...",
    "test_path": "...",
    "timestamp": "2025-10-30 16:45:23"
  }
]
```

<br>

---

<br>

## 🚀 Usage Examples

### 1. Configure Environment

Edit `config/settings.py`:

```python
import os

# Set API key
OPENAI_API_KEY = os.getenv("OPENAI_API_KEY", "your-api-key")

# Select model
LLM_MODEL = "gpt-4o-2024-05-13"  # or "deepseek-r1-distill-qwen-14b"

# Select prompt
PROMPT_PATH = "prompts/test_outdated_prompt.txt"
```

Or set via environment variables:

```bash
export OPENAI_API_KEY="sk-..."
export LLM_MODEL="gpt-4o-2024-05-13"
```

<br>

### 2. Run Baseline Identification

```python
from batch_identification import BatchProcessor

# Initialize processor
processor = BatchProcessor(
    project_name="kafka",
    root_dir="reviewed_data_final/kafka",
    output_dir="identification_results_base"
)

# Batch processing
processor.process_all_samples()

# View summary statistics
processor.print_summary()
```

<br>

### 3. Run Enhanced Identification (with Field Alignment)

```python
from batch_identification_new import BatchProcessor

# Initialize processor (automatically invokes get_aligned_field.py)
processor = BatchProcessor(
    project_name="kafka",
    root_dir="reviewed_data_final/kafka",
    output_dir="identification_results_new"
)

# Batch processing
processor.process_all_samples()
```

<br>

### 4. Batch Process Multiple Projects

```python
projects = [
    "biojava", "cactoos", "commons-collections",
    "commons-compress", "commons-configuration",
    "commons-lang", "commons-math", "dubbo",
    "flink", "geode", "httpcomponents-client",
    "james-project", "kafka", "mockito", "ta4j"
]

for project in projects:
    processor = BatchProcessor(
        project_name=project,
        root_dir=f"reviewed_data_final/{project}",
        output_dir="identification_results_base"
    )
    processor.process_all_samples()
    print(f"✅ {project} completed")
```

<br>

---

<br>

## 📈 Results Analysis

### View Identification Accuracy

```python
import pandas as pd

# Read results
df = pd.read_csv("identification_results_base/kafka/kafka_results.csv")

# Calculate accuracy (compare with manual annotation labels)
# POSITIVE = test needs update, NEGATIVE = test does not need update
df['correct'] = (
    ((df['label'] == 'POSITIVE') & (df['needs_update'] == True)) |
    ((df['label'] == 'NEGATIVE') & (df['needs_update'] == False))
)

accuracy = df['correct'].mean()
print(f"Identification accuracy: {accuracy:.2%}")
```

<br>

### Analyze Misclassified Samples

```python
# Find misclassified samples
wrong_predictions = df[~df['correct']]

print(f"Number of misclassified samples: {len(wrong_predictions)}")
print("\nMisclassification details:")
for _, row in wrong_predictions.iterrows():
    print(f"Commit: {row['commit']}, Sample: {row['sample_id']}")
    print(f"  Annotation: {row['label']}, Prediction: {row['needs_update']}")
    print(f"  Reason: {row['reason']}\n")
```

<br>

---

<br>

## 🔄 Relationship with Other Modules

```
build_dataset (Dataset Construction)
    ↓
    Output: reviewed_data_final/
    ↓
identification (Test Outdatedness Identification)  ← [Current Module]
    ↓
    Output: identification_results_base/ | identification_results_new/
    ↓
update (Test Update Suggestion Generation)
    ↓
    Output: Specific test update suggestions
```

<br>

---

<br>

## ⚙️ Configuration Parameters

### LLM Model Selection

| Model | Performance | Cost | Use Case |
|-------|------------|------|----------|
| `gpt-4o` | ⭐⭐⭐⭐⭐ | 💰💰💰 | Best accuracy, suitable for research |
| `gpt-4-turbo` | ⭐⭐⭐⭐ | 💰💰 | High cost-effectiveness |
| `deepseek-r1-distill-qwen-14b` | ⭐⭐⭐⭐ | 💰 | Open-source alternative, low cost |
| `deepseek-r1-distill-qwen-7b` | ⭐⭐⭐ | 💰 | Fast processing, lowest cost |

<br>

### Prompt Version Selection

| Prompt | Features | Recommended Scenario |
|--------|----------|---------------------|
| `test_outdated_prompt.txt` | Basic version, concise | General change identification |
| `test_outdated_prompt_new.txt` | Enhanced with field alignment info | Complex dependency analysis |

<br>

