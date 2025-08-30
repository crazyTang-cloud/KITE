import os
import json
import shutil

# 设置你的原始 JSON 文件所在的文件夹路径
input_folder = r'D:\MySITAR-II V3.0\Feature\dubbo'
output_folder = r'D:\identification_update\dataset\dubbo'
# 设置输出文件夹路径
positive_folder = os.path.join(output_folder, 'POSITIVE')
negative_folder = os.path.join(output_folder, 'NEGATIVE')

# 创建输出文件夹（如果不存在）
os.makedirs(positive_folder, exist_ok=True)
os.makedirs(negative_folder, exist_ok=True)

# 遍历所有 JSON 文件
for filename in os.listdir(input_folder):
    if filename.endswith('.json'):
        file_path = os.path.join(input_folder, filename)
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                data = json.load(f)
            label = data.get("label", "").upper()
            if label == "POSITIVE":
                shutil.copy(file_path, os.path.join(positive_folder, filename))
            elif label == "NEGATIVE":
                shutil.copy(file_path, os.path.join(negative_folder, filename))
        except Exception as e:
            print(f"Error processing {filename}: {e}")