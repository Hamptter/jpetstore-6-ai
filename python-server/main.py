#
#    Copyright 2010-2026 the original author or authors.
#
#    Licensed under the Apache License, Version 2.0 (the "License");
#    you may not use this file except in compliance with the License.
#    You may obtain a copy of the License at
#
#       https://www.apache.org/licenses/LICENSE-2.0
#
#    Unless required by applicable law or agreed to in writing, software
#    distributed under the License is distributed on an "AS IS" BASIS,
#    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
#    See the License for the specific language governing permissions and
#    limitations under the License.
#


import open_clip
import torch
import torch.nn.functional as F

from PIL import Image
from fastapi import FastAPI, UploadFile, File
from io import BytesIO

# 1. FastAPI 서버 생성
app = FastAPI()

# 2. BioCLIP 모델 불러오기
model, _, preprocess_val = open_clip.create_model_and_transforms(
    "hf-hub:imageomics/bioclip"
)

device = "cuda" if torch.cuda.is_available() else "cpu"

model.to(device)
model.eval()

print(f"BioCLIP 모델 로딩 완료 / device: {device}")


# 3. 서버 연결 확인용 API
@app.get("/")
def health_check():
    return {"status": "running", "device": device}


# 4. 이미지 임베딩 추출 API
@app.post("/embedding")
async def get_embedding(file: UploadFile = File(...)):

    # 이미지 파일 읽기
    contents = await file.read()

    # 이미지 전처리
    img = Image.open(BytesIO(contents)).convert("RGB")
    img = preprocess_val(img).unsqueeze(0).to(device)

    # 이미지 임베딩 추출
    with torch.no_grad():
        image_features = model.encode_image(img)

        # 정규화
        image_features = F.normalize(image_features, dim=-1)

    # Tensor -> List
    feature = image_features.squeeze(0).cpu().tolist()

    print(f"{file.filename} / {len(feature)}차원")

    # JSON 반환
    return {
        "embedding": feature
    }
