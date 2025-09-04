import os

from utils.sample import Sample
from utils.identification_message import IdentificationMessage
from utils.error_message import ErrorMessage
from utils.AST import JavaStructureAPI
from utils.replace_method import replace_test_function_regex
from utils.environment import Environment
from utils.diff_generator import generate_function_diff
from utils.logger import Logger
from llm.test_updater import TestFunctionUpdater
from llm.rag_for_reaccept.chroma_retriever import LangChainMethodDiffRetriever
from sample_config.sample_base_info import SAMPLE_BASE_INFO


class BaseTestUpdateOrchestrator:
    """Base test function update orchestrator, uses TestFunctionUpdater for updates"""

    def __init__(self, sample_base_dir, error_info_base_dir, repo_base_dir,
                 log_base_dir, project_name, commit_id, test_commit_id,
                 sample_id, max_iterations=3):
        self.sample_base_dir = sample_base_dir
        self.error_info_base_dir = error_info_base_dir
        self.repo_base_dir = repo_base_dir
        self.log_base_dir = log_base_dir
        self.project_name = project_name
        self.commit_id = commit_id
        self.test_commit_id = test_commit_id
        self.sample_id = sample_id
        self.max_iterations = max_iterations

        self._initialize_components()
        self.rag_info = self.rag_for_reaccept()

    def rag_for_reaccept(self):
        retriever = LangChainMethodDiffRetriever(
            openai_api_key=os.getenv('OPENAI_API_KEY')
        )
        print("Starting RAG retrieval...")
        results = retriever.retrieve_from_content(
            self.sample.method_diff_product,
            n_results=3,
            exclude_coordinates=(self.project_name, self.commit_id, self.sample_id)
        )
        print("RAG retrieval completed, samples ranked top:")
        for result in results:
            print(result)

        rag_info_production_diffs = []
        rag_info_old_tests = []
        rag_info_new_tests = []
        data_dir = r"D:\identification_update\update\llm\rag_for_reaccept\Reaccept_train"

        for result in results:
            rag_info_dir = os.path.join(data_dir, result[0],result[1], result[2])
            rag_info_production_diff_path = os.path.join(rag_info_dir, "method_diff_product.diff")
            rag_info_old_test_path = os.path.join(rag_info_dir, "old_test.java")
            rag_info_new_test_path = os.path.join(rag_info_dir, "new_test.java")

            rag_info_production_diff = open(rag_info_production_diff_path, 'r', encoding='utf-8').read()
            rag_info_old_test = open(rag_info_old_test_path, 'r', encoding='utf-8').read()
            rag_info_new_test = open(rag_info_new_test_path, 'r', encoding='utf-8').read()

            rag_info_production_diffs.append(rag_info_production_diff)
            rag_info_old_tests.append(rag_info_old_test)
            rag_info_new_tests.append(rag_info_new_test)

        return rag_info_production_diffs, rag_info_old_tests, rag_info_new_tests

    def _initialize_components(self):
        """Initialize all necessary components"""
        self.sample = Sample(self.sample_base_dir, self.repo_base_dir,
                             self.project_name, self.commit_id, self.sample_id)

        self.logger = Logger(self.log_base_dir, self.project_name,
                             self.commit_id, self.sample_id)

        self.environment = Environment(self.project_name, self.repo_base_dir)

        self.updater = TestFunctionUpdater(
            api_key=os.getenv('OPENAI_API_KEY'),
            model_name="gpt-4o-ca",
            temperature=0,
        )

    def _log_initial_info(self):
        """Log initial information"""
        self.logger.write_log(self.sample.old_test, title="outdated test method")
        self.logger.round_increase()

    def _perform_initial_update(self):
        """Perform initial test function update"""
        result = self.updater.update_test_function(
            self.sample.method_diff_product,
            self.sample.old_test,
            self.rag_info[0],  # Use production diff from RAG retrieved sample
            self.rag_info[1],  # Use old test code from RAG retrieved sample
            self.rag_info[2],  # Use new test code from RAG retrieved sample

        )
        return result

    def _display_update_result(self, result, iteration_num):
        """Display update result"""
        print(f"\n=== Round {iteration_num} Update Result ===")
        print("=== Updated Test Code ===")
        print(result.updated_test_code)
        print("\n=== Update Explanation ===")
        print(result.explanation)

        print("=== Diff Information with Target ===")
        target_diff = generate_function_diff(result.updated_test_code, self.sample.new_test)
        print(target_diff)

        self.logger.write_log(result.updated_test_code, title="updated test method")
        self.logger.write_log(result.explanation, title="explanation of update")

    def _perform_first_replacement(self, result):
        """Perform the first automatic test function replacement"""
        print("\nStarting automatic test function replacement...")

        self.environment.reset()
        self.environment.status()
        self.environment.checkout(self.sample.commit_id)

        original_function = (self.sample.new_test if self.commit_id == self.test_commit_id
                             else self.sample.old_test)

        flag = replace_test_function_regex(
            original_function_text=original_function,
            updated_function_text=result.updated_test_code,
            test_file_path=self.sample.test_file_path,
            repo_root=self.repo_base_dir + "/" + self.project_name
        )

        if not flag:
            print("Test function replacement failed!")
            return False

        print("Automatic replacement completed!")
        return True

    def _perform_subsequent_replacement(self, result):
        print("\nStarting automatic test function replacement...")

        original_function = self.updater.get_test_code_to_be_covered()
        flag = replace_test_function_regex(
            original_function_text=original_function,
            updated_function_text=result.updated_test_code,
            test_file_path=self.sample.test_file_path,
            repo_root=self.repo_base_dir + "/" + self.project_name
        )
        if not flag:
            print("Test function replacement failed!")
            return False

        print("Automatic replacement completed!")
        return True

    def _get_multiline_input_with_separator(self, prompt, end_marker="END"):
        """Use specific separator to end multiline input, won't close standard input stream"""
        print(prompt)
        print(f"After input completion, type '{end_marker}' on a separate line to end input:")

        lines = []
        while True:
            try:
                line = input()
                if line.strip() == end_marker:
                    break
                lines.append(line)
            except EOFError:
                print(f"\nEOF detected, automatically ending input")
                break
            except KeyboardInterrupt:
                print(f"\nUser cancelled input")
                return None

        return '\n'.join(lines)

    def _get_multiline_input_with_double_enter(self, prompt):
        """Use double enter to end multiline input"""
        print(prompt)
        print("After input completion, press Enter twice consecutively to end input:")

        lines = []
        empty_line_count = 0

        while True:
            try:
                line = input()
                if line.strip() == "":
                    empty_line_count += 1
                    if empty_line_count >= 2:
                        # Remove trailing empty lines
                        while lines and lines[-1].strip() == "":
                            lines.pop()
                        break
                    lines.append(line)
                else:
                    empty_line_count = 0
                    lines.append(line)
            except EOFError:
                print(f"\nEOF detected, automatically ending input")
                break
            except KeyboardInterrupt:
                print(f"\nUser cancelled input")
                return None

        return '\n'.join(lines)

    def _get_multiline_input_single_line_mode(self, prompt):
        """Single line mode for multiline text input, use \\n to represent newlines"""
        print(prompt)
        print("Please paste multiline error information as a single line, use \\n for newlines, or paste directly (automatic newline handling):")

        try:
            text = input("Error information: ")
            # Handle escaped newlines
            if '\\n' in text:
                text = text.replace('\\n', '\n')
            return text
        except EOFError:
            print(f"\nEOF detected")
            return None
        except KeyboardInterrupt:
            print(f"\nUser cancelled input")
            return None

    def _get_user_feedback_first_round(self):
        """Get user feedback for the first round"""
        try:
            is_exit = input("Exit? (y/n): ")
            if is_exit.lower() == 'y':
                return None, True
        except EOFError:
            print("\nInput stream closed, program exiting")
            return None, True

        print("Continuing execution, please provide error information")

        # Provide multiple input methods for user selection
        print("\nPlease select input method:")
        print("1. Use END separator to end input")
        print("2. Use double enter to end input")
        print("3. Single line input mode")

        try:
            choice = input("Please select input method (1/2/3): ").strip()
        except EOFError:
            print("\nInput stream closed, program exiting")
            return None, True

        error_info = None

        if choice == "1":
            error_info = self._get_multiline_input_with_separator("Please enter error information:")
        elif choice == "2":
            error_info = self._get_multiline_input_with_double_enter("Please enter error information:")
        elif choice == "3":
            error_info = self._get_multiline_input_single_line_mode("Please enter error information:")
        else:
            print("Invalid selection, using default method (END separator)")
            error_info = self._get_multiline_input_with_separator("Please enter error information:")

        if error_info is None:
            return None, True

        if error_info.strip():
            print("The error information you entered is:")
            print("=" * 50)
            print(error_info)
            print("=" * 50)
            self.logger.write_log(error_info, title="feedback information")


        return error_info.strip(), False

    def _get_user_feedback_subsequent_rounds(self, result):
        """Get user feedback for subsequent rounds"""

        print("The updated test code is displayed above.")

        try:
            is_exit = input("Exit? (y/n): ")
            if is_exit.lower() == 'y':
                return None, True
        except EOFError:
            print("\nInput stream closed, program exiting")
            return None, True

        print("Please provide error information after manual test execution")

        # Provide multiple input methods for user selection
        print("\nPlease select input method:")
        print("1. Use END separator to end input")
        print("2. Use double enter to end input")
        print("3. Single line input mode")

        try:
            choice = input("Please select input method (1/2/3): ").strip()
        except EOFError:
            print("\nInput stream closed, program exiting")
            return None, True

        error_info = None

        if choice == "1":
            error_info = self._get_multiline_input_with_separator("Please enter error information:")
        elif choice == "2":
            error_info = self._get_multiline_input_with_double_enter("Please enter error information:")
        elif choice == "3":
            error_info = self._get_multiline_input_single_line_mode("Please enter error information:")
        else:
            print("Invalid selection, using default method (END separator)")
            error_info = self._get_multiline_input_with_separator("Please enter error information:")

        if error_info is None:
            return None, True

        if error_info.strip():
            print("The error information you entered is:")
            print("=" * 50)
            print(error_info)
            print("=" * 50)

            self.logger.write_log(error_info, title="feedback information")

        return error_info.strip(), False

    def _perform_refinement(self, error_info, situation_description):
        """Perform refinement based on error information"""
        self.logger.round_increase()

        if situation_description == "Compilation error":
            prompt = f"The modified test function encountered compilation errors: {error_info}\n" \
                     f"Please re-attempt updating the test function according to the feedback compilation errors, ensuring it can pass the test\n"
        elif situation_description == "Test Runtime failure":
            prompt = f"The modified test function encountered runtime errors: {error_info}\n" \
                     f"Please re-attempt updating the test function according to the feedback failure information, ensuring it can pass the test\n"
        elif situation_description == "Coverage insufficient":
            prompt = f"The modified test function has insufficient coverage: {error_info}\n" \
                     f"Please refine the test function better to make coverage score higher, while ensuring it can still pass the test\n"
        else:
            exit("Invalid situation feedback ?, exiting program")

        result = self.updater.continue_refinement(prompt)

        return result

    def run(self):
        """Run the complete test update process"""
        try:
            # Initialize logger
            self._log_initial_info()

            # Perform initial update
            print("Starting initial test function update...")
            result = self._perform_initial_update()

            # First round: automatic replacement
            self._display_update_result(result, 1)

            # Wait for user confirmation and execute automatic replacement
            try:
                _ = input("LLM output completed\nPress any character + Enter to execute automatic replacement operation...")
            except EOFError:
                print("Input stream closed, program exiting")
                return

            # Execute first automatic replacement
            if not self._perform_first_replacement(result):
                return

            # Get first round feedback
            error_info, should_exit = self._get_user_feedback_first_round()

            if should_exit:
                print("User chose to exit")
                print(f"token consumption summary:{self.updater.get_total_tokens()}")
                return

            if not error_info:
                print("No error information provided, process ended")
                return
            else:
                situation  = input("\nSelect the situation that best describes the error:\n"
                         "1. Compilation error\n"
                         "2. Test Runtime failure\n"
                         "3. Coverage insufficient\n"
                         "Please choose a number then press Enter to continue...").strip()
                if situation in SITUATION_DICT:
                    situation_description = SITUATION_DICT[situation]
                    self.logger.write_log(situation_description, title="feedback_catagory")
                else:
                    exit("Invalid situation feedback, exiting program")


            # Subsequent rounds: manual replacement
            iteration = 2

            while iteration <= self.max_iterations:
                print(f"\nStarting round {iteration} refinement...")

                # Perform refinement based on error information
                result = self._perform_refinement(error_info, situation_description)

                # Display update result
                self._display_update_result(result, iteration)

                try:
                    _ = input(
                        "LLM output completed\nPress any character + Enter to execute automatic replacement operation...")
                except EOFError:
                    print("Input stream closed, program exiting")
                    return

                if not self._perform_subsequent_replacement(result):
                    return

                # Get user feedback (manual mode)
                error_info, should_exit = self._get_user_feedback_subsequent_rounds(result)

                if should_exit:
                    print("User chose to exit")
                    break

                if not error_info:
                    print("No error information provided, process ended")
                    return
                else:
                    situation = input("\nSelect the situation that best describes the error:\n"
                                      "1. Compilation error\n"
                                      "2. Test Runtime failure\n"
                                      "3. Coverage insufficient\n"
                                      "Please choose a number then press Enter to continue...").strip()
                    if situation in SITUATION_DICT:
                        situation_description = SITUATION_DICT[situation]
                        self.logger.write_log(situation_description, title="feedback catagory")
                    else:
                        exit("Invalid situation feedback, exiting program")

                iteration += 1

            if iteration > self.max_iterations:
                print(f"Maximum iteration count {self.max_iterations} reached, process ended")
                self.logger.write_log(
                    f"Failed to update in {self.max_iterations} turns, exit",
                    title="update summary"
                )

            print("Test update process completed")
            print(f"token consumption summary:{self.updater.get_total_tokens()}")


        except Exception as e:
            print(f"Exception occurred during program execution: {e}")
            import traceback
            traceback.print_exc()


# Configuration parameters
SAMPLE_BASE_DIR = "./reviewed_data"
INFO_BASE_DIR = "./identification_results"
ERROR_INFO_BASE_DIR = "./processed_data"
REPO_BASE_DIR = "./repository"
LOG_BASE_DIR = "./results_base"
SITUATION_DICT = {
    "1": "Compilation error",
    "2": "Test Runtime failure",
    "3": "Coverage insufficient"
}
sample_base_info = SAMPLE_BASE_INFO()
project_name = sample_base_info.project_name
commitID = sample_base_info.commit_id
testcommitID = sample_base_info.test_commit_id
sampleID = sample_base_info.sample_id

if __name__ == "__main__":
    orchestrator = BaseTestUpdateOrchestrator(
        sample_base_dir=SAMPLE_BASE_DIR,
        error_info_base_dir=ERROR_INFO_BASE_DIR,
        repo_base_dir=REPO_BASE_DIR,
        log_base_dir=LOG_BASE_DIR,
        project_name=project_name,
        commit_id=commitID,
        test_commit_id=testcommitID,
        sample_id=sampleID,
        max_iterations=3  # Maximum iteration count
    )

    orchestrator.run()