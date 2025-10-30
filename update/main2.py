import os
import sys

from utils.sample import Sample
from utils.identification_message import IdentificationMessage
from utils.error_message import ErrorMessage
from utils.AST_change_info import ASTChangeAnalysis
from utils.replace_method import replace_test_function_regex
from utils.environment import Environment
from utils.diff_generator import generate_function_diff
from utils.logger import Logger
from llm.test_updater import TestFunctionUpdater
from llm.test_updater_v2 import TestFunctionUpdaterV2
from sample_config.sample_base_info import SAMPLE_BASE_INFO



class TestUpdateOrchestrator:
    """Test function update orchestrator, responsible for managing the entire test update process"""

    def __init__(self, sample_base_dir, info_base_dir, sample_info_base_dir,
                 repo_base_dir, log_base_dir, project_name, commit_id,
                 test_commit_id, sample_id, max_iterations=3):
        self.sample_base_dir = sample_base_dir
        self.info_base_dir = info_base_dir
        self.sample_info_base_dir = sample_info_base_dir
        self.repo_base_dir = repo_base_dir
        self.log_base_dir = log_base_dir
        self.project_name = project_name
        self.commit_id = commit_id
        self.test_commit_id = test_commit_id
        self.sample_id = sample_id
        self.max_iterations = max_iterations

        self._initialize_components()

    def _initialize_components(self):
        """Initialize all necessary components"""
        self.sample = Sample(self.sample_base_dir, self.repo_base_dir,
                             self.project_name, self.commit_id, self.sample_id)

        self.identification_message = IdentificationMessage(
            self.info_base_dir, self.project_name, self.commit_id, self.sample_id)

        self.error_message = ErrorMessage(
            self.sample_info_base_dir, self.project_name, self.commit_id, self.sample_id)

        self.change_analysis = ASTChangeAnalysis(
            self.sample_info_base_dir, self.project_name, self.commit_id, self.sample_id,True)

        self.logger = Logger(self.log_base_dir, self.project_name,
                             self.commit_id, self.sample_id)

        self.environment = Environment(self.project_name, self.repo_base_dir)

        self.updater = TestFunctionUpdaterV2(
            api_key=os.getenv('OPENAI_API_KEY'),
            model_name="gpt-4o-2024-05-13",
            temperature=0,
        )

    def _log_initial_info(self):
        """Log initial information"""
        self.logger.write_log(self.sample.old_test, title="outdated test method")
        self.logger.write_log(self.error_message.error_message, title="error message")
        self.logger.round_increase()

    def _perform_initial_update(self):
        """Perform initial test function update"""
        result = self.updater.update_test_function(
            self.sample.method_diff_product,
            self.sample.old_test,
            self.sample.field_aligned,
            self.error_message.error_message,
            self.error_message.error_line_dependency_content,
            self.change_analysis.imports_analysis,
            self.identification_message.message,
            self.sample.file_prodiff,
            self.change_analysis.change_analysis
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

        print("Continuing execution, please provide error information when executing updated test cases")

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
                     f"Message above includes error_info、error line and related lines. Please re-attempt updating the test function according to the feedback compilation errors, ensuring it can pass the test\n"
        elif situation_description == "Test Runtime failure":
            prompt = f"The modified test function encountered runtime errors: {error_info}\n" \
                     f"Message above includes error_info、error line and related lines. Please re-attempt updating the test function according to the feedback failure information, ensuring it can pass the test\n"
        elif situation_description == "Coverage insufficient":
            prompt = f"The modified test function has insufficient coverage: {error_info}\n" \
                     f"Message above includes error_info、error line and related lines. Please refine the test function better to make coverage score higher, while ensuring it can still pass the test\n"
        else:
            exit("Invalid situation feedback?, exiting program")

        result = self.updater.continue_refinement(prompt)

        return result

    def run(self):
        try:
            self._log_initial_info()

            print("Starting initial test function update...")
            result = self._perform_initial_update()

            self._display_update_result(result, 1)

            try:
                _ = input("LLM output completed\nPress any character + Enter to execute automatic replacement operation...")
            except EOFError:
                print("Input stream closed, program exiting")
                return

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
                        self.logger.write_log(situation_description, title="feedback_catagory")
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
SAMPLE_INFO_BASE_DIR = "./processed_data"
REPO_BASE_DIR = "./repository"
LOG_BASE_DIR = "./results"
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
    orchestrator = TestUpdateOrchestrator(
        sample_base_dir=SAMPLE_BASE_DIR,
        info_base_dir=INFO_BASE_DIR,
        sample_info_base_dir=SAMPLE_INFO_BASE_DIR,
        repo_base_dir=REPO_BASE_DIR,
        log_base_dir=LOG_BASE_DIR,
        project_name=project_name,
        commit_id=commitID,
        test_commit_id=testcommitID,
        sample_id=sampleID,
        max_iterations=3  # Maximum iteration count
    )

    orchestrator.run()