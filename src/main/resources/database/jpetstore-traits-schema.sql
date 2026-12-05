--
--    Copyright 2010-2026 the original author or authors.
--
--    Licensed under the Apache License, Version 2.0 (the "License");
--    you may not use this file except in compliance with the License.
--    You may obtain a copy of the License at
--
--       https://www.apache.org/licenses/LICENSE-2.0
--
--    Unless required by applicable law or agreed to in writing, software
--    distributed under the License is distributed on an "AS IS" BASIS,
--    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
--    See the License for the specific language governing permissions and
--    limitations under the License.
--

-- Sample extension: original PRODUCT and ITEM rows are unchanged.
CREATE TABLE KNOWLEDGE_SOURCE (
 SOURCE_ID VARCHAR(40) PRIMARY KEY,
 TITLE VARCHAR(200) NOT NULL,
 SOURCE_URL VARCHAR(500) NOT NULL,
 CONTENT_SHA256 VARCHAR(64) NOT NULL,
 LICENSE_NOTE VARCHAR(500) NOT NULL,
 NOTES CLOB
);
CREATE TABLE TRAIT_DEFINITION (
 TRAIT_CODE VARCHAR(100) PRIMARY KEY,
 CATEGORY_ID VARCHAR(10) NOT NULL REFERENCES CATEGORY(CATID),
 SOURCE_LABEL VARCHAR(150) NOT NULL,
 IS_SUMMARY BOOLEAN NOT NULL,
 INTERPRETATION_NOTE VARCHAR(500) NOT NULL
);
CREATE TABLE PRODUCT_TRAIT_SCORE (
 PRODUCTID VARCHAR(10) NOT NULL REFERENCES PRODUCT(PRODUCTID),
 TRAIT_CODE VARCHAR(100) NOT NULL REFERENCES TRAIT_DEFINITION(TRAIT_CODE),
 SOURCE_ID VARCHAR(40) NOT NULL REFERENCES KNOWLEDGE_SOURCE(SOURCE_ID),
 SCORE INTEGER NOT NULL,
 PRIMARY KEY(PRODUCTID, TRAIT_CODE, SOURCE_ID),
 CONSTRAINT CK_TRAIT_SAMPLE_SCORE CHECK(SCORE BETWEEN 1 AND 5)
);
