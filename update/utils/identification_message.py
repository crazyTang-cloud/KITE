import pandas as pd
from pathlib import Path

class IdentificationMessage:
    def __init__(self, base_dir:str, project_name:str, commit_id:str, sample_id:str):
        self.project_name = project_name
        self.commit_id = commit_id
        self.sample_id = sample_id
        self._project_name = self.project_name + "_positive"
        self.csv_path = Path(base_dir) / project_name / f"{project_name}_positive" / "batch_results.csv"
        if not self.csv_path.exists():
            print(f"CSV file not found at {self.csv_path}")
            self.is_correct = True
            self.message = "CSV file not found."
        else:
            self.is_correct, self.message = self.parse_csv()



    def parse_csv(self):
        df = pd.read_csv(self.csv_path)

        df['project'] = df['project'].astype(str)
        df['commit'] = df['commit'].astype(str)
        df['sample_id'] = df['sample_id'].astype(str)

        result = df[(df['project'] == self._project_name) &
                    (df['commit'] == self.commit_id) &
                    (df['sample_id'] == self.sample_id)]

        if not result.empty:
            is_correct = result.iloc[0]['is_correct']
            if(is_correct):
                print("identification is True, get identification message")
                message = result.iloc[0]['reason']
                return is_correct, message
            else:
                print("identification is False, get identification message")
                return False, "Identification is False, no valid reason or information provided."

        else:
            print("Not found identification message in csv")
            return False, "No matching record found in the CSV file."


