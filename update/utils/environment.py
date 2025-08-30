from pathlib import Path
import os


class Environment:
    def __init__(self,project_name: str,base_dir: str):
        self.project_name = project_name
        self.base_dir = base_dir
        self.repo_path = Path(base_dir) / project_name
        self.root = os.getcwd()

    def reset(self):
        os.chdir(self.repo_path)
        command = "git reset --hard"
        pipe = os.popen(command)
        result = pipe.buffer.read().decode(encoding='utf-8')
        pipe.close()
        os.chdir(self.root)
        print("********************************************")
        print("git reset --hard executed")
        print("********************************************")

    def checkout(self, commit_id: str):
        os.chdir(self.repo_path)
        command = f"git checkout {commit_id}"
        pipe = os.popen(command)
        result = pipe.buffer.read().decode(encoding='utf-8')
        pipe.close()
        os.chdir(self.root)
        print("********************************************")
        print(f"git checkout {commit_id} executed")
        print(f"output:{result}")
        print("********************************************")

    def status(self):
        os.chdir(self.repo_path)
        command = "git status"
        pipe = os.popen(command)
        result = pipe.buffer.read().decode(encoding='utf-8')
        pipe.close()
        os.chdir(self.root)
        print("********************************************")
        print(f"git status executed")
        print(f"output:{result}")
        print("********************************************")

    def build_module(self, module_dir):
        os.chdir(module_dir)
        command = "mvn -DskipTests -Dmaven.javadoc.skip=true clean install"
        pipe = os.popen(command)
        result = pipe.buffer.read().decode(encoding='gbk')
        pipe.close()
        os.chdir(self.root)
        print("********************************************")
        print(f"mvn clean install -DskipTests executed in {module_dir}")
        print(f"output:{result}")
        print("********************************************")

    def run_test_method(self, module_dir, test_class, test_method):
        os.chdir(module_dir)
        command = f"mvn -Dtest={test_class}#{test_method} test"
        pipe = os.popen(command)
        result = pipe.buffer.read().decode(encoding='gbk')
        pipe.close()
        os.chdir(self.root)
        print("********************************************")
        print(f"mvn -Dtest={test_class}#{test_method} test executed in {module_dir}")
        print(f"output:{result}")
        print("********************************************")

    def run_test_class(self, module_dir, test_class):
        os.chdir(module_dir)
        command = f"mvn -Dtest={test_class} test"
        pipe = os.popen(command)
        result = pipe.buffer.read().decode(encoding='gbk')
        pipe.close()
        os.chdir(self.root)
        print("********************************************")
        print(f"mvn -Dtest={test_class} test executed in {module_dir}")
        print(f"output:{result}")
        print("********************************************")