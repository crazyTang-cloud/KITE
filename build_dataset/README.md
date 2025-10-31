# 📊 Build Dataset

> **A comprehensive pipeline for mining and constructing experimental datasets of method-level production-test function change pairs.**

This directory contains tools for extracting, evaluating, and analyzing production-test function change pairs at the method-level granularity.

<br>

## 🎯 Pipeline Overview

The complete workflow is organized into **four main stages**:

```
┌─────────────────────────────────────────────────────────────────────┐
│  1️⃣  AUTOMATED MINING                                               │
│     ├─ method_extractor_positive.py   → Co-change pairs (positive)  │
│     └─ method_extractor_negative.py   → Non-co-change pairs (neg.)  │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│  2️⃣  MANUAL EVALUATION                                              │
│     ├─ empirical_study.py / _en.py    → UI-based review             │
│     └─ get_kappa_score.py             → Inter-rater reliability     │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│  3️⃣  DATASET ORGANIZATION                                           │
│     ├─ reset_labels.py                → Normalize labels            │
│     ├─ reset_sample_numbers.py        → Renumber samples            │
│     └─ spliter.py                      → Split by label             │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│  4️⃣  AUXILIARY TOOLS                                                │
│     ├─ fetch_file_data.py             → Fetch from GitHub           │
│     ├─ llm_assistant/                 → LLM-assisted analysis       │
│     └─ Other utilities                                              │
└─────────────────────────────────────────────────────────────────────┘
```

<br>

---

<br>

## 1️⃣ Stage 1: Automated Mining

**Objective:** Extract method-level production-test function change pairs from software repositories to form an initial candidate set (with noise).

<br>

### 📄 `method_extractor_positive.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Mine **co-change pairs** of production-test functions |
| **Output** | Positive sample candidates (marked as "outdated") |
| **Characteristics** | Identifies change pairs that may indicate test outdatedness based on co-change patterns |

<br>

### 📄 `method_extractor_negative.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Mine **non-co-change pairs** of production-test functions |
| **Output** | Negative sample candidates (marked as "not outdated") |
| **Characteristics** | Identifies cases where production code changed but tests remained unchanged and valid |

<br>

---

<br>

## 2️⃣ Stage 2: Manual Evaluation

**Objective:** Remove noise from the initial candidate set through human review to ensure dataset quality.

<br>

### 📄 `empirical_study.py` / `empirical_study_en.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Visual UI review tool designed for the dataset structure (bilingual: Chinese & English) |
| **Usage** | Human reviewers examine samples one by one through the UI to verify label correctness |
| **Operations** | Confirm, modify, or delete samples to eliminate noisy data |

<br>

<img src="README.assets/image-20251030163620040.png" alt="image-20251030163620040" style="zoom: 50%;" />

### 📄 `get_kappa_score.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Calculate **Cohen's Kappa coefficient** between multiple reviewers |
| **Usage** | Assess inter-rater consistency for controversial samples |
| **Follow-up** | Resolve discrepancies through discussion or discard highly disputed samples |

<br>

---

<br>

## 3️⃣ Stage 3: Dataset Organization

**Objective:** Normalize the manually reviewed dataset to produce the final, usable dataset.

<br>

### 📄 `reset_labels.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Batch reset and normalize all sample labels |
| **Usage** | Unify label format and correct label inconsistencies |

<br>

### 📄 `reset_sample_numbers.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Renumber sample IDs to ensure sequential numbering |
| **Usage** | Reorganize numbering after sample deletion to maintain clear dataset structure |

<br>

### 📄 `spliter.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Split samples into different directories by label |
| **Usage** | Separate and store positive/negative samples (POSITIVE / NEGATIVE folders) |

<br>

---

<br>

## 4️⃣ Stage 4: Auxiliary Tools

### 🔧 Data Acquisition & Supplementation

<br>

#### 📄 `fetch_file_data.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Fetch complete file content and diff information from GitHub API |
| **Usage** | Supplement missing source file information and obtain full code context |

<br>

#### 📄 `remove_file_data.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Batch delete specified file data |
| **Usage** | Clean up unnecessary data files |

<br>

#### 📄 `test_file_data.py`

| Attribute | Description |
|-----------|-------------|
| **Purpose** | Test file data integrity |
| **Usage** | Verify that data files are correctly fetched |

<br>

### 🤖 LLM-Assisted Analysis

<br>

#### 📁 `llm_assistant/`

**Purpose:** Use large language models to assist in analyzing the rationality of sample labels.

**Module Structure:**

```
llm_assistant/
├── main.py                    → Main entry point
├── main_why_positive.py       → Analyze why a sample is positive
├── main_why_negative.py       → Analyze why a sample is negative
├── core/
│   ├── chains.py              → Chain invocation logic
│   ├── schema.py              → Data schema definitions
│   └── eval_parser.py         → Result parser
├── llm/
│   ├── openai_llm.py          → OpenAI interface
│   └── deepseek_llm.py        → DeepSeek interface
└── prompts/
    ├── assistant.txt          → General prompt templates
    ├── negative_assistant.txt → Negative sample prompts
    └── test_outdated_prompt.txt → Outdated test prompts
```

**Usage:** Assist reviewers in understanding complex samples and provide evidence for label judgment.

<br>

---

<br>

## 📁 Output Directory Structure

```
/identification/reviewed_data_final/
├── biojava/
│   ├── <commit_hash_1>/
│   │   ├── 1/
│   │   │   ├── old_product.java
│   │   │   ├── new_product.java
│   │   │   ├── old_test.java
│   │   │   ├── new_test.java
│   │   │   ├── file.diff
│   │   │   └── label.txt
│   │   └── 2/
│   └── <commit_hash_2>/
├── cactoos/
├── commons-collections/
├── commons-compress/
├── commons-configuration/
├── commons-lang/
├── commons-math/
├── dubbo/
├── flink/
├── geode/
├── httpcomponents-client/
├── james-project/
├── kafka/
├── mockito/
└── ta4j/
```

<br>

---

<br>

## 🚀 Usage Example

### Step 1: Run Automated Mining

```bash
# Mine positive samples (co-change pairs)
python method_extractor_positive.py

# Mine negative samples (non-co-change pairs)
python method_extractor_negative.py
```

<br>

### Step 2: Launch Manual Review

```bash
# Use English version (or use empirical_study.py for Chinese)
python empirical_study_en.py
```

<br>

### Step 3: Calculate Inter-Rater Reliability *(optional, for multiple reviewers)*

```bash
# Calculate Cohen's Kappa score
python get_kappa_score.py
```

<br>

### Step 4: Organize Dataset

```bash
# Normalize labels
python reset_labels.py

# Renumber samples
python reset_sample_numbers.py

# Split into POSITIVE/NEGATIVE folders
python spliter.py
```

<br>

### Step 5: Supplement Auxiliary Information

```bash
# Fetch complete file information from GitHub
python fetch_file_data.py

# Run LLM-assisted analysis
python llm_assistant/main.py
```

<br>

---



