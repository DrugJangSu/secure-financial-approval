## 2026-12-09 · M0-1
- 한 일: IntelliJ에서 Spring Boot 4.2.0 프로젝트 생성(Java 21, Gradle, 의존성 4개: Spring Web, Spring Data JPA, Validation, MySQL Driver). .gitignore에 .env 추가. Git 저장소를 만들고 첫 커밋.
- 확인한 것: 서버를 실행하면 "Failed to configure a DataSource" 오류로 실패한다(DB 설정이 아직 없어서 예상된 결과). git check-ignore -v .env 로 .env가 Git에서 제외되는 것을 확인.
- 배운 것: JPA가 서버 시작 때 DB 연결을 요구하는데, DB 주소(url)를 아직 적지 않아서 실패한다. 아직 완전히 이해하지는 못했다. M0-3에서 DB를 연결하며 다시 확인한다.
- 문제가 있었다면: 첫 커밋의 추가 줄 수(476줄)가 PLAN.md 분량에 비해 너무 적다는 지적을 받았다 → wc -l 로 확인하니 PLAN.md와 DEVELOPMENT_LOG.md가 빈 파일이었다 → 내용을 채웠다 → wc -l 로 줄 수를 다시 확인한 뒤 두 번째 커밋으로 올렸다.
- 다음에 할 일: M0-2 — 프로젝트 루트에 docker-compose.yml을 만들고 MySQL 서비스를 정의한다.

## 2026-12-10 · M0-2
- 한 일:
  - 프로젝트 루트에 `.env`를 만들고 값 네 개(DB 이름, 앱 전용 계정, 앱 계정 비밀번호, root 비밀번호)를 적었다.
  - `docker-compose.yml`을 작성했다: 이미지 `mysql:8.4`, 포트 `127.0.0.1:3308:3306`, 환경변수 네 개는 `${...}`로 `.env`에서 가져오고, 볼륨 `mysql-data`를 `/var/lib/mysql`에 연결.
  - `docker compose up -d`로 컨테이너를 띄웠다.
- 확인한 것:
  - `cut -d= -f1 .env`로 키 네 개가 들어 있는 것, `git status`에 `.env`가 나오지 않는 것.
  - `docker compose ps`에서 상태 Up, 포트 `127.0.0.1:3308->3306/tcp`.
  - `docker compose logs mysql`에서 "ready for connections", Version 8.4.11, port 3306.
  - 앱 전용 계정으로 컨테이너 안에서 로그인(`docker compose exec`)해 `SELECT VERSION()`이 8.4.11, `SHOW DATABASES`에 `sfas`가 있는 것. 시스템 DB(`mysql`, `sys`)는 이 계정에 보이지 않았다.
  - 맥에서 3308 포트로 직접 접속하는 것은 아직 확인하지 않았다. M0-3에서 Spring을 연결하며 확인한다.
- 배운 것:
  - Docker Desktop은 그대로 두고, 그 안에 이 프로젝트용 컨테이너를 새로 만드는 것이다. `docker-compose.yml`은 그 컨테이너를 어떻게 띄울지 적은 주문서다.
  - 이미지는 `이름:태그` 형식으로 적는다.
  - 포트는 `맥:컨테이너` 순서다. 컨테이너 안은 3306 그대로이고 맥 쪽만 3308로 바꿨다(3306은 부트캠프 MySQL이 사용). 앞에 `127.0.0.1`을 붙이면 내 맥에서만 접속된다.
  - 비밀번호는 `.env`에만 두고 compose 파일에는 `${이름표}`만 적는다. Compose는 같은 폴더의 `.env`를 자동으로 읽지만 Spring은 자동으로 읽지 않는다.
  - 볼륨은 컨테이너 밖의 보관함이다. `/var/lib/mysql`에 연결해 두어야 컨테이너를 지워도 데이터가 남는다.
- 문제가 있었다면: 실행 중 발생한 오류는 없었다. 작성 단계에서 `image`를 `MySQL 8.4`로, `ports`를 `3306:3306`으로 적고 볼륨 줄의 `:/var/lib/mysql`을 빠뜨렸는데, 실행 전 리뷰에서 고쳤다.
- 다음에 할 일: M0-3 — `application.yaml`에 DB 접속 설정을 적고, `.env` 값을 Spring에 넘기는 방법을 정한다.