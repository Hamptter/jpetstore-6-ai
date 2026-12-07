"""Build the catalog's reference vectors using the running BioCLIP service."""

import json
import re
from pathlib import Path

import httpx

ROOT = Path(__file__).resolve().parent.parent
CATALOG = ROOT / "src/main/resources/database/jpetstore-hsqldb-dataload.sql"
WEBAPP = ROOT / "src/main/webapp"
OUTPUT = ROOT / "src/main/resources/product-image-embeddings.json"
ROWS = re.compile(
    r"^INSERT INTO PRODUCT \([^\r\n]+\) VALUES \('([^']+)','[^']+','[^']+'.*?,"
    r"'(images/[^']+)'\);",
    re.MULTILINE | re.DOTALL,
)


def main():
    vectors = {}
    rows = ROWS.findall(CATALOG.read_text(encoding="utf-8"))
    if not rows or len(dict(rows)) != len(rows):
        raise ValueError("Catalog product images could not be read unambiguously")
    with httpx.Client(base_url="http://127.0.0.1:8000", timeout=45) as client:
        for product_id, image in rows:
            path = WEBAPP / image
            with path.open("rb") as photo:
                response = client.post("/embedding", files={"file": (path.name, photo)})
            response.raise_for_status()
            vector = response.json()["embedding"]
            if len(vector) != 512:
                raise ValueError(f"Unexpected embedding dimension for {product_id}")
            vectors[product_id] = [round(value, 7) for value in vector]
    staged = OUTPUT.with_suffix(".tmp")
    staged.write_text(json.dumps(vectors, separators=(",", ":")) + "\n", encoding="utf-8")
    staged.replace(OUTPUT)
    print(f"Indexed {len(vectors)} product photos.")


if __name__ == "__main__":
    main()
