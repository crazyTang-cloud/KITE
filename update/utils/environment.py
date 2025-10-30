import shutil
import subprocess
from pathlib import Path
import os
import xml.etree.ElementTree as ET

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

    # def build_module(self, module_dir):
    #     os.chdir(module_dir)
    #     command = "mvn -DskipTests -Dmaven.javadoc.skip=true clean install"
    #     pipe = os.popen(command)
    #     result = pipe.buffer.read().decode(encoding='gbk')
    #     pipe.close()
    #     os.chdir(self.root)
    #     print("********************************************")
    #     print(f"mvn clean install -DskipTests executed in {module_dir}")
    #     print(f"output:{result}")
    #     print("********************************************")
    #
    # def run_test_method(self, module_dir, test_class, test_method):
    #     os.chdir(module_dir)
    #     command = f"mvn -Dtest={test_class}#{test_method} test"
    #     pipe = os.popen(command)
    #     result = pipe.buffer.read().decode(encoding='gbk')
    #     pipe.close()
    #     os.chdir(self.root)
    #     print("********************************************")
    #     print(f"mvn -Dtest={test_class}#{test_method} test executed in {module_dir}")
    #     print(f"output:{result}")
    #     print("********************************************")
    #
    # def run_test_class(self, module_dir, test_class):
    #     os.chdir(module_dir)
    #     command = f"mvn -Dtest={test_class} test"
    #     pipe = os.popen(command)
    #     result = pipe.buffer.read().decode(encoding='gbk')
    #     pipe.close()
    #     os.chdir(self.root)
    #     print("********************************************")
    #     print(f"mvn -Dtest={test_class} test executed in {module_dir}")
    #     print(f"output:{result}")
    #     print("********************************************")

    def _run_cmd(self, command: str, quiet: bool = True, env_overrides: dict | None = None):
        if not quiet:
            print("********************************************")
            print(f"exec: {command}")
        # 合并环境变量（仅对子进程生效）
        env = os.environ.copy()
        if env_overrides:
            env.update(env_overrides)

        result = subprocess.run(
            command,
            shell=True,
            capture_output=True,
            text=True,
            env=env
        )
        stdout = result.stdout or ""
        stderr = result.stderr or ""
        rc = result.returncode

        if not quiet:
            # if stdout.strip():
            #     print("[stdout]")
            #     print(stdout)
            print(f"[exit_code] {rc}")
            print("********************************************")

        return rc, stdout, stderr

    def _env_for_jdk(self, jdk_home_var: str) -> dict | None:
        """
        根据环境变量名（如 'JAVA11_HOME' / 'JAVA6_HOME' / 'JAVA8_HOME'）构造仅对子进程生效的环境
        """
        jdk_home = os.environ.get(jdk_home_var)
        if not jdk_home:
            print(f"[warn] {jdk_home_var} 未设置，跳过。")
            return None
        jdk_bin = str(Path(jdk_home) / "bin")
        env = os.environ.copy()
        env["JAVA_HOME"] = jdk_home
        # 把该 JDK 的 bin 放到 PATH 前面，避免系统里其他 java 抢先
        env["PATH"] = jdk_bin + os.pathsep + env.get("PATH", "")
        return env

    def mvn_compile_main(self, module: str, extra_args: str = "", quiet: bool = True,
                         env_overrides: dict | None = None) -> int:
        cmd = f"mvn -pl {module} -am -q -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8 clean compile {extra_args}".strip()
        rc, out, err = self._run_cmd(cmd, quiet=quiet, env_overrides=env_overrides)
        return rc

    def mvn_compile_test_only(self, module: str, extra_args: str = "", quiet: bool = True,
                              env_overrides: dict | None = None) -> int:
        cmd = f"mvn -pl {module} -q -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8 test-compile {extra_args}".strip()
        rc, out, err = self._run_cmd(cmd, quiet=quiet, env_overrides=env_overrides)
        return rc

    def mvn_run_test_method(self, module: str, test_class: str, method: str = None,
                            extra_args: str = "", quiet: bool = True,
                            env_overrides: dict | None = None) -> int:
        test_selector = test_class
        cmd = (
            f"mvn -pl {module} -q -Dtest={test_selector} "
            f"-DfailIfNoTests=false test {extra_args}"
        ).strip()
        rc, _, _ = self._run_cmd(cmd, quiet=quiet, env_overrides=env_overrides)
        return rc

    def mvn_test_outcome(self, module: str, test_class: str, method: str = None,
                         extra_compile_args: str = "", extra_test_args: str = "",
                         quiet: bool = False) -> str:
        """
        依次尝试 JDK 11 → 6 → 8。只要在某个 JDK 下 main/test-compile 都成功，就用该 JDK 执行测试。
        三个都编译失败才返回编译失败。
        """
        jdk_order = ["JAVA11_HOME", "JAVA6_HOME", "JAVA8_HOME"]

        cwd = os.getcwd()
        try:
            os.chdir(self.repo_path)
            print(f"Changed working directory to {os.getcwd()}")

            last_stage = "main"  # 记录最后失败阶段：main or test
            for jdk_var in jdk_order:
                env_over = self._env_for_jdk(jdk_var)
                if env_over is None:
                    continue
                if not quiet:
                    print(f"[info] 尝试使用 {jdk_var} = {env_over.get('JAVA_HOME')}")

                rc_main = self.mvn_compile_main(module, extra_args=extra_compile_args,
                                                quiet=quiet, env_overrides=env_over)
                if rc_main != 0:
                    last_stage = "main"
                    if not quiet:
                        print(f"[info] 使用 {jdk_var} main 编译失败，切换下一个 JDK…")
                    continue

                rc_test = self.mvn_compile_test_only(module, extra_args=extra_test_args,
                                                     quiet=quiet, env_overrides=env_over)
                if rc_test != 0:
                    last_stage = "test"
                    if not quiet:
                        print(f"[info] 使用 {jdk_var} test-compile 失败，切换下一个 JDK…")
                    continue

                # 编译(含测试编译)都过了，用同一套环境跑测试
                rc_run = self.mvn_run_test_method(module, test_class, method,
                                                  quiet=quiet, env_overrides=env_over)
                return "\ntest pass !!!\n" if rc_run == 0 else "\ntest fail。。。\n"

            # 三个 JDK 都没能通过
            if last_stage == "main":
                return "compile_error_main(all jdks)"
            else:
                return "compile_error_test(all jdks)"
        finally:
            os.chdir(cwd)
