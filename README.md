# 📚 Project Overview: Identification Update

Welcome to the **KiTE** project! This repository is designed to facilitate the automated identification and updating of test methods to adapt to production code changes. The project is divided into three main modules, each with its own specific functionality and workflow. Below is an overview of the modules:

---

## 1️⃣ Build Dataset

The **Build Dataset** module is responsible for constructing experimental datasets of method-level production-test function change pairs. It provides tools for automated mining, manual evaluation, dataset organization, and auxiliary analysis.

### Key Features:
- **Automated Mining**: Extract co-change and non-co-change pairs of production-test functions.
- **Manual Evaluation**: Use UI-based tools to review and refine the dataset.
- **Dataset Organization**: Normalize labels, renumber samples, and split data into positive/negative categories.
- **Auxiliary Tools**: Fetch file data, test data integrity, and leverage LLM-assisted analysis.

For detailed information, refer to the [Build Dataset README](build_dataset/README.md).

---

## 2️⃣ Identification

The **Identification** module leverages large language models (LLMs) to determine whether test methods have become outdated due to production code changes. It processes the dataset constructed in the Build Dataset module and outputs identification results.

### Key Features:
- **Batch Processing**: Analyze multiple samples to identify outdated tests.
- **LLM Analysis Chain**: Use prompt templates and structured output parsing for accurate results.
- **Enhanced Identification**: Incorporate field alignment information for improved accuracy.
- **Output Formats**: Results are saved in both CSV and JSON formats for further analysis.

For detailed information, refer to the [Identification README](identification/README.md).

---

## 3️⃣ Update

The **Update** module focuses on generating automated test update suggestions to adapt outdated test methods to production code changes. It builds on the results from the Identification module and provides both baseline and enhanced methods for test updates.

### Key Features:
- **Environment Validation**: Filter high-quality outdated test samples and validate their environment.
- **Test Update Generation**: Compare baseline and enhanced methods for generating test updates.
- **Ablation Studies**: Evaluate the contribution of different information sources to update quality.
- **Result Analysis**: Output results for both control and experimental groups.

For detailed information, refer to the [Update README](update/README.md).

---

## 🔗 Module Relationships

```
Build Dataset → Identification → Update
```
- The **Build Dataset** module constructs the dataset used by the **Identification** module.
- The **Identification** module identifies outdated tests, which are then updated by the **Update** module.

---

For more details, please refer to the individual module READMEs linked above.