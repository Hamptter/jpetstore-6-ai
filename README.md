# JPetStore AI Search — Team Snapshot

JPetStore 내부 검색창에서 자연어 조건을 해석하고, 상품 DB와 저장된 품종 지식을 함께 검색하는 팀 공유본입니다. 원본은 [shawnlyshawn/jpetstore-6-ai](https://github.com/shawnlyshawn/jpetstore-6-ai)이며 MyBatis JPetStore 기반입니다.

## 실행 방법 (Windows)

1. JDK 21과 Git을 설치하고 이 브랜치를 clone합니다.
2. 프로젝트 루트에서 `.env.example`을 `.env`로 복사한 뒤, 본인의 OpenAI API 키를 `OPENAI_API_KEY=` 뒤에 입력합니다. 키는 공유하거나 커밋하지 않습니다.
3. 처음 실행하거나 코드를 바꾼 뒤에는 PowerShell에서 아래 명령을 실행합니다.

```powershell
.\start-local.cmd -Build
```

빌드된 상태에서는 `.\start-local.cmd`로 실행합니다. 브라우저에서 http://localhost:8080/jpetstore/catalog 에 접속합니다. 종료는 서버 터미널에서 Ctrl+C입니다.

기본 모델은 코드의 `gpt-6-luna`입니다. 계정에서 사용할 수 있는 다른 모델을 쓸 경우 `.env`의 `OPENAI_MODEL`에 지정합니다. Responses API의 JSON Schema 구조화 출력과 reasoning 설정을 지원하는 모델이 필요합니다. AI 요청에는 각자의 API 비용이 발생합니다.

## 포함된 변경

- 기존 검색창 통합: 단순 카테고리 검색은 로컬 처리, 복합 문장은 AI 조건 추출
- 색상 제외, 가격, AND/OR 조건 및 상품별 이미지 연결
- 저장된 품종 설명과 점수를 이용한 RAG 검색, 원문 ID 기반 근거 표시
- 활동성 등 일부 점수 조건의 고정 기준 및 품종별 적합/부적합 진단
- 소동물 카테고리의 햄스터 이미지와 메인 화면 연결

로컬 진단: http://localhost:8080/jpetstore/catalog/searchDiagnostics

검색 예시:
- `dogs without white or cream fur`
- `Find me a cat that is easy to care for, but not cream-colored.`
- `dog with short fur but not grey`
- `white dogs or green birds`

## 데이터와 검증 범위

DB는 내장 HSQLDB이며 시작할 때 SQL 스크립트로 초기화됩니다. 별도 MySQL 설치는 필요하지 않습니다. 재시작 시 실행 중 추가한 회원·주문 정보는 유지되지 않습니다.

129개 자동 테스트 통과. 마지막 실제 API 확인에서 위 관리 난이도 고양이 검색과 짧은 털 개 검색은 각각 4개 결과를 반환했습니다. 설명 기반 AI 판단은 모델과 응답에 따라 달라질 수 있으며, 품종 경향은 개별 동물의 보장이 아닙니다. ‘관리하기 쉬움’은 일반적인 관리 책임이 없다는 뜻이 아닙니다.

API 키, 실행 로그, 빌드 결과물은 저장소에 포함하지 않습니다. 이미지 검색·배너 생성·작명 기능의 완성본을 뜻하는 공유본은 아닙니다.

---

MyBatis JPetStore
=================

[![Java CI](https://github.com/mybatis/jpetstore-6/actions/workflows/ci.yaml/badge.svg)](https://github.com/mybatis/jpetstore-6/actions/workflows/ci.yaml)
[![Container Support](https://github.com/mybatis/jpetstore-6/actions/workflows/support.yaml/badge.svg)](https://github.com/mybatis/jpetstore-6/actions/workflows/support.yaml)
[![Coverage Status](https://coveralls.io/repos/github/mybatis/jpetstore-6/badge.svg?branch=master)](https://coveralls.io/github/mybatis/jpetstore-6?branch=master)
[![Docs](https://img.shields.io/badge/docs-mybatis.org-blue?logo=github)](https://mybatis.org/jpetstore-6/)
[![License](https://img.shields.io/:license-apache-brightgreen.svg)](https://www.apache.org/licenses/LICENSE-2.0.html)

![mybatis-jpetstore](https://mybatis.org/images/mybatis-logo.png)

JPetStore 6 is a full web application built on top of MyBatis 3 and Spring 5.

## Other versions that you may want to know about

- JPetstore on top of Spring, Spring MVC, MyBatis 3, and Spring Security https://github.com/making/spring-jpetstore
- JPetstore with Vaadin and Spring Boot with Java Config https://github.com/igor-baiborodine/jpetstore-6-vaadin-spring-boot
- JPetstore on MyBatis Spring Boot Starter https://github.com/kazuki43zoo/mybatis-spring-boot-jpetstore

## Run on Application Server
Running JPetStore sample under Tomcat (using the [cargo-maven2-plugin](https://codehaus-cargo.github.io/cargo/Maven2+plugin.html)).

- Clone this repository

  ```
  $ git clone https://github.com/mybatis/jpetstore-6.git
  ```

- Build war file

  ```
  $ cd jpetstore-6
  $ ./mvnw clean package
  ```

- Startup the Tomcat server and deploy web application

  ```
  $ ./mvnw cargo:run -P tomcat9
  ```

  > Note:
  >
  > We provide maven profiles per application server as follow:
  >
  > | Profile             | Description                         |
  > | ------------------- | ----------------------------------- |
  > | tomcat9 (preferred) | Running under the Tomcat 9.0        |
  > | glassfish5          | Running under the GlassFish 5       |
  > | jetty12-ee8         | Running under the Jetty 12          |
  > | liberty26-ee8       | Running under the WebSphere Liberty |
  > | payara5             | Running under the Payara 5          |
  > | resin4              | Running under the Resin 4           |
  > | tomee8              | Running under the TomEE 8.0         |
  > | wildfly26           | Running under the WildFly 26        |

- Run application in browser http://localhost:8080/jpetstore/
- Press Ctrl-C to stop the server.

- When using 'glassfish5', it must run under java 8 as it does not work with newer versions.  The code is set to 'D:/jdk/jdk-1.8.0.501'.  Your usage likely differs, so simply call with '-Dcargo.java.home=PATH-TO-JDK8'.
- When using 'payara', the full maven build must run under java 17, this is unlike glassfish5 due to how it connects with cargo.  In that case, use '-Denforcer.skip=true' to accomplish.

## Run on Docker
```
docker build . -t jpetstore
docker run -p 8080:8080 jpetstore
```
or with Docker Compose:
```
docker compose up -d
```

## Try integration tests

Perform integration tests for screen transition.

```
$ ./mvnw clean verify -P tomcat9
```
