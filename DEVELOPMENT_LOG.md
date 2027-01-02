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

## 2026-12-10 · 시크릿 점검 훅 추가 (M0-2 이후)
- 한 일:
  - 비밀번호 같은 값이 실수로 커밋되지 않도록, AI 도구(ChatGPT)가 작성한 시크릿 점검 훅과 설정을 저장소에 추가했다.
  - 추가된 것: `.githooks/pre-commit`·`pre-push`(커밋·push 직전에 자동 실행), `scripts/secret_guard.py`(파일 이름 검사 + Gitleaks 내용 검사), `.gitleaks.toml`(검사 규칙), `.gitignore` 제외 목록, `scripts/install-hooks.sh`, `scripts/SECRET_CHECK.md`.
- 확인한 것:
  - 커밋과 push 때 각각 "Secret check passed."가 출력되는 것.
  - 가짜 비밀번호 한 줄을 넣은 임시 파일을 커밋하려 하자 `BLOCKED leak-test.txt:1 [literal-password-or-token]`이 출력되고 커밋이 실패하는 것. 확인 뒤 임시 파일을 지웠고 `git status`는 clean.
  - push된 커밋 6개를 패턴으로 검사한 결과 비밀번호 형태의 값과 민감한 파일 경로가 발견되지 않았다.
  - `.env`를 강제로 추가했을 때 차단되는지는 직접 확인하지 않았다.
- 배운 것:
  - Git 훅은 커밋이나 push 직전에 자동으로 실행되는 스크립트다. 검사가 실패하면 커밋 자체가 만들어지지 않는다.
  - 훅은 저장소를 복제하는 것만으로는 켜지지 않는다. 다른 컴퓨터에서는 `scripts/install-hooks.sh`를 실행해야 한다.
  - 검사 규칙은 `${이름표}` 형태의 참조는 통과시키고, 직접 적은 값은 막는다. 자동 검사가 모든 비밀을 잡지는 못하므로 `.env`를 Git에서 제외하는 것이 여전히 기본 방어다.
- 문제가 있었다면: 오류는 없었다. 다만 이 변경이 `Update`라는 메시지로 커밋됐다. 이후 커밋은 기존 형식(`chore:`, `docs:`)을 유지한다.
- 알아 둘 것:
  - `application-local.yaml`처럼 프로필 이름이 붙은 설정 파일은 `.gitignore`와 훅이 모두 막는다. M0-3에서 프로필 설정을 어디에 둘지 먼저 정한다.
  - 비밀번호·토큰을 다루는 평범한 코드(M4)가 오탐으로 막힐 수 있다. 그때 실제로 확인하고 규칙을 조정한다.
  - `.gitignore`가 `log/`, `logs/`, `credentials/`, `secrets/` 폴더를 제외하므로 자바 패키지에 이 이름을 쓰지 않는다.
- 다음에 할 일: M0-3 — 프로필 설정 파일을 어디에 둘지 정한 뒤, `application.yaml`에 DB 접속 설정을 적는다.

## 2026-12-10 · M0-3 (1) DB 접속 설정
- 한 일:
  - 시작 전에 두 가지를 정했다.
    - 프로필 설정 위치: `application.yaml` 하나에 두고 `---`로 문서를 나눈다. 대안은 훅과 `.gitignore` 규칙을 풀고 `application-local.yaml`로 분리하는 것이었다. 두 안의 안전성은 같고(어느 쪽이든 파일에는 `${이름}` 참조만 적는다), 설정이 열 줄 남짓인 지금은 차단 테스트까지 마친 훅을 건드리지 않는 쪽을 골랐다. 파일이 길어지면 그때 나눈다.
    - `.env` 값을 Spring에 넘기는 방법: Spring이 `.env`를 직접 읽게 한다(`spring.config.import`). 대안은 IntelliJ 실행 설정에 환경변수를 넣는 것이었다. 그 방법은 IntelliJ에서 실행할 때만 적용되고 저장소에 남지 않아, 터미널 실행과 테스트에 같은 설정을 또 해야 한다.
  - 사전 점검 두 가지를 했다: `.env`에 Compose와 Spring이 다르게 읽을 문자(따옴표, `$`, `\`, `#`, 불필요한 공백, `export`)가 있는지, 맥에서 3308 포트가 열려 있는지.
  - `application.yaml`을 작성했다. 첫 문서(공통)에 `.env` 가져오기, 기본 프로필 `local`, 계정과 비밀번호 참조를 적고, `local` 문서에 접속 주소 `jdbc:mysql://127.0.0.1:3308/${DB_NAME}`을 적었다.
- 확인한 것:
  - `.env` 형식 점검 명령(`grep`)에서 아무것도 출력되지 않았다.
  - `nc -zv 127.0.0.1 3308` 결과가 succeeded.
  - IntelliJ에서 서버를 실행한 로그:
    - `No active profile set, falling back to 1 default profile: "local"`
    - `HikariPool-1 - Start completed.`
    - Database info에 JDBC URL `jdbc:mysql://127.0.0.1:3308/sfas`, Database version 8.4.11
    - `Tomcat started on port 8080`, `Started SecureFinancialApprovalApplication in 1.323 seconds`
  - 위 로그로 M0-2에서 미확인으로 남긴 "맥에서 3308로 앱 전용 계정 접속"이 확인됐다.
  - 터미널에서 `./gradlew test`가 BUILD SUCCESSFUL(기본 테스트 `contextLoads` 통과). IntelliJ 밖에서도 `.env`가 읽힌다.
- 배운 것:
  - M0-1의 "Failed to configure a DataSource"는 접속 주소(url)가 없어서 난 오류였다. JPA는 서버가 켜질 때 DB에 연결하려 하고, 그러려면 주소, 계정, 비밀번호 세 가지가 필요하다.
  - YAML은 들여쓰기 깊이가 곧 소속이다. `datasource`가 한 단계 깊으면 설정 이름이 `spring.config.datasource.url`이 되어 Spring이 찾지 못한다.
  - 빈 줄은 문서를 나누지 못한다. `---`가 있어야 두 문서가 되고, 없으면 `spring:`이 한 문서에 두 번 나온 것으로 읽힌다.
  - 접속 주소는 `jdbc:mysql://호스트:포트/DB이름`이고 포트는 하나만 적는다. `3308:3306`처럼 두 개를 적는 것은 Compose의 표기다. Spring은 맥에서 실행되므로 맥 쪽 번호(3308)만 쓴다.
  - `${이름}` 표기는 Compose와 같지만 읽는 주체가 Spring이다. Spring은 `.env`를 기본으로 읽지 않으므로 가져오기 한 줄(`optional:file:.env[.properties]`)이 필요하다.
  - 프로필을 지정하지 않으면 `spring.profiles.default`에 적은 프로필이 쓰인다. 이 설정은 프로필 조건이 달린 문서에는 둘 수 없어 첫 문서에 적었다.
- 문제가 있었다면: 실행 중 발생한 오류는 없었다. 작성 단계에서 `---`를 빠뜨리고, 아래쪽 `datasource`를 한 단계 깊게 적고, 주소 끝을 `3308:3306`으로 적었는데, 실행 전 리뷰에서 고쳤다.
- 알아 둘 것:
  - `.env`를 Compose와 Spring이 함께 읽는다. 값에 따옴표, `$`, `\`를 넣으면 두 쪽이 다르게 읽어 로그인이 실패한다. 값을 바꿀 때는 형식 점검 명령을 다시 돌린다.
  - `.env` 경로는 실행 위치 기준이다. 프로젝트 루트가 아닌 곳에서 실행하면 찾지 못한다.
  - 앱이 쓰지 않는 root 계정 값까지 Spring이 읽어 들인다. 로컬 전용이라 그대로 두고 한계로 적는다.
  - 테스트가 지금은 개발용 DB(`sfas`)에 붙는다. M0-4에서 test 프로필과 테스트용 DB로 분리한다.
  - 시작 로그에 `spring.jpa.open-in-view` 경고(WARN)가 한 줄 나온다. 오류가 아니며 지금은 그대로 둔다. 컨트롤러에서 JPA를 쓰기 시작할 때(M2) 값을 정한다.
- 다음에 할 일: M0-3 이어서 — `/health` 컨트롤러 클래스를 만든다.

## 2026-12-10 · M0-3 (2) /health 컨트롤러와 테스트
- 한 일:
  - `health` 패키지에 `HealthController`를 만들었다. `GET /health`에 `{"status":"UP"}`으로 응답한다.
  - 같은 패키지(`src/test` 쪽)에 `HealthControllerTest`를 만들었다. `@WebMvcTest(HealthController.class)`와 MockMvc로 "200이 오고 본문의 `status`가 `UP`"인지 확인한다.
- 확인한 것:
  - 서버를 다시 켠 뒤 `curl -i http://localhost:8080/health` 결과가 `HTTP/1.1 200`, 본문 `{"status":"UP"}`.
  - `./gradlew test`가 BUILD SUCCESSFUL.
  - `build/test-results/test`에 결과 파일이 두 개(`SecureFinancialApprovalApplicationTests`, `HealthControllerTest`) 있어, 새 테스트가 실제로 실행된 것을 확인했다. 성공했을 때는 터미널에 테스트 건수가 나오지 않아 따로 확인했다.
  - 기대값을 일부러 틀리게 바꿔 테스트가 실패하는지 보는 확인은 하지 않았다.
- 배운 것:
  - 컨트롤러는 요청이 들어오는 입구다. `@RestController`는 "반환값을 그대로 응답 본문으로 보낸다", `@GetMapping("/health")`는 "이 주소의 GET 요청을 이 메서드가 맡는다"는 표시다. 기본 패키지 아래에 두면 Spring이 찾아서 객체로 만들어 둔다.
  - `Map`을 반환하면 JSON으로 바뀌어 나간다.
  - 코드를 고치거나 새로 만들면 서버를 다시 켜야 반영된다. 실행 중인 서버는 켜질 때 읽은 것을 그대로 들고 있다.
  - `curl`은 터미널에서 HTTP 요청을 보내는 프로그램이고, `-i`는 응답의 상태 줄과 헤더까지 보여 달라는 옵션이다.
  - MockMvc는 서버를 띄우지 않고 가짜 HTTP 요청을 보내는 도구다. `@WebMvcTest`는 지정한 컨트롤러와 웹 관련 부품만 준비하고 DB에는 연결하지 않는다. 서버 전체를 띄우는 `@SpringBootTest`(`contextLoads`)와 다르다.
  - Spring Boot 4에서는 `WebMvcTest`의 import 경로가 `org.springframework.boot.webmvc.test.autoconfigure`다. 예전 자료의 경로와 다르다.
  - 테스트의 성공과 실패는 반환값이 아니라 예외로 전달된다. `andExpect`는 기대와 다르면 예외를 던지고, JUnit이 그것을 받아 실패로 기록한다. 그래서 테스트 메서드는 `void`다.
  - `throws Exception`은 예외를 던지는 동작이 아니라 "이 메서드에서 예외가 밖으로 나갈 수 있다"는 표시다. 실제로 던지는 것은 메서드 안의 `throw`다.
- 문제가 있었다면:
  - 컨트롤러를 만든 뒤 `curl`이 404를 돌려줬다 → 컨트롤러를 만들기 전에 켠 서버가 계속 실행 중이었다 → 서버를 정지하고 다시 실행했다 → `curl`로 200과 `{"status":"UP"}`을 확인했다.
  - `git status`, `git diff`, `git add`, `git commit`, `git push`를 한 번에 붙여 넣었더니 커밋이 되지 않았다 → `git diff`가 넘겨 보기 화면을 띄워 멈췄고, 뒤따르던 명령은 실행되지 않았다 → `q`로 빠져나온 뒤 `git add`부터 다시 실행했다 → 커밋과 push 출력으로 확인했다. 이후 명령 묶음에는 `git diff`를 넣지 않고, 필요하면 `git --no-pager diff`를 쓴다.
  - 작성 단계에서 컨트롤러의 키를 `statis`로, 테스트의 JSON 경로를 `$.message`로 잘못 적었는데 리뷰에서 고쳤다.
- 알아 둘 것:
  - 이전 터미널 출력이 터미널에 통째로 붙여 넣어져 zsh가 한 줄씩 실행하려 한 일이 있었다. 실제로 실행된 `git add`, `git commit`, `git push`는 변경이 없어 아무것도 바꾸지 않았다.
- 다음에 할 일: M0-4 — 테스트용 DB를 따로 만들고 `application.yaml`에 test 프로필 문서를 추가한다.


## 2026-12-10 · M0-4 테스트용 DB, test 프로필, 실행 문서
- 한 일:
  - 테스트용 DB를 만드는 방법을 정했다. 고른 것은 "테스트용 MySQL 컨테이너를 하나 더 둔다"이다. 대안은 같은 컨테이너에 초기화 스크립트로 DB를 하나 더 만드는 것, root로 접속해 수동으로 만드는 것이었다. 고른 방식은 M0-2에서 쓴 블록을 한 번 더 쓰면 되고, 스크립트나 수동 절차 없이 `docker compose up -d`만으로 재현되며, 서버 자체가 달라 테스트가 개발 데이터에 닿기 어렵다. 대신 컨테이너가 하나 더 떠서 메모리를 더 쓴다.
  - `docker-compose.yml`에 `mysql-test` 서비스를 추가했다. 기존 블록과 다른 곳은 서비스 이름, 맥 쪽 포트(3309), DB 이름(`${DB_NAME}_test`) 세 가지다. 볼륨은 연결하지 않았다.
  - `application.yaml`에 `test` 문서를 추가했다. 접속 주소는 `jdbc:mysql://127.0.0.1:3309/${DB_NAME}_test`.
  - `build.gradle`의 테스트 설정에 `systemProperty 'spring.profiles.active', 'test'`를 추가했다. 대안은 테스트 클래스마다 `@ActiveProfiles`를 붙이는 것이었는데, 붙이는 것을 잊은 테스트가 조용히 개발용 DB에 붙을 수 있어 고르지 않았다.
  - `.env.example`을 만들었다. 키 이름은 `.env`와 같고 비밀번호 자리에는 `YOUR_`로 시작하는 견본 값만 적었다.
  - `README.md` 초안을 만들었다(실행 방법, 테스트, 포트, 설정 구조, 비밀 값 관리, 한계).
- 확인한 것:
  - 추가 전에 `nc -zv 127.0.0.1 3309`가 Connection refused(포트가 비어 있음).
  - `docker compose up -d` 뒤 `docker compose ps`에 두 컨테이너가 보인다(`3308->3306`, `3309->3306`). 기존 컨테이너는 Running으로 그대로였다.
  - 테스트용 컨테이너가 받은 계정 값으로 접속해 `SHOW DATABASES`에 `sfas_test`가 있는 것.
  - `./gradlew test`가 BUILD SUCCESSFUL. 결과 파일에서 두 테스트 모두 `profile is active: "test"`, `SecureFinancialApprovalApplicationTests`의 접속 주소가 `jdbc:mysql://127.0.0.1:3309/sfas_test`.
  - `HealthControllerTest`의 결과 파일에는 접속 주소가 없다. `@WebMvcTest`는 DB에 연결하지 않는다는 것이 결과로 확인됐다.
  - `git check-ignore -v`에서 `.env`는 제외 규칙에, `.env.example`은 예외 규칙(`!.env.example`)에 걸린다.
  - 터미널에서 `./gradlew bootRun`으로 서버가 실행된다. 로그에 기본 프로필 `local`, 접속 주소 `jdbc:mysql://127.0.0.1:3308/sfas`, `Started ... in 1.277 seconds`. 다른 탭에서 `curl -i http://localhost:8080/health`가 200과 `{"status":"UP"}`.
- 확인하지 않은 것:
  - `.env.example`을 복사해 `.env`를 새로 만드는 것부터 시작하는 전체 절차. 새 폴더에서 처음부터 따라 해 보는 검증은 M8에서 한다.
  - IntelliJ의 실행 버튼으로 테스트를 돌릴 때도 `test` 프로필이 적용되는지. 적용되지 않으면 그 테스트는 개발용 DB에 붙는다. M1에서 IntelliJ로 테스트를 처음 돌릴 때 확인한다.
- 배운 것:
  - Compose 파일의 `services:` 아래에는 서비스를 여러 개 적을 수 있고, `docker compose up -d`는 파일과 실제 상태를 비교해 없는 것만 새로 만든다.
  - 겹치면 안 되는 것은 맥 쪽 포트다. 컨테이너 안쪽 포트는 컨테이너마다 분리돼 있어 모두 3306이어도 된다.
  - 컨테이너의 DB 이름과 계정은 컨테이너가 처음 만들어질 때 한 번만 적용된다. 띄운 뒤에 바꾸려면 다시 만들어야 한다.
  - 테스트용 DB의 이름까지 다르게 두면, 포트를 잘못 적었을 때 "그 DB가 없다"는 오류로 드러난다.
  - `systemProperty`는 테스트를 실행하는 프로그램에 값을 넘긴다. `spring.profiles.active`가 지정되면 기본 프로필(`local`)은 쓰이지 않는다.
  - Gradle은 지난 실행과 달라진 것이 없으면 테스트를 다시 돌리지 않고 `up-to-date`로 표시한다.
  - `git check-ignore -v`는 예외 규칙(`!`로 시작)이 적용된 경우도 출력한다. 맨 앞의 `!`는 "제외하지 않는다"는 뜻이다.
  - `.env`는 환경변수 목록을 파일로 적어 둔 것이다. IntelliJ 실행 설정에 넣던 것과 원칙은 같고 두는 자리가 다르다. `.env.example`은 저장소를 받은 사람에게 필요한 키를 알려 주는 견본이다.
  - `./gradlew bootRun`은 서버가 켜져 있는 동안 `80% EXECUTING`에 머문다. 정상이다.
- 문제가 있었다면:
  - `docker compose exec mysql-test ...`가 "is not running"으로 실패했다 → 파일에 블록을 추가하기 전이었고 `docker compose up -d`도 하지 않았다 → 블록을 추가하고 `up -d`를 실행했다 → `docker compose ps`에서 두 컨테이너를 확인했다.
  - 테스트용 컨테이너에 손으로 로그인하니 Access denied가 두 번 나왔다 → 로그에서 준비 완료(`port: 3306`)를 확인한 뒤에도 거부됐으므로 타이밍 문제가 아니었다 → 컨테이너가 받은 계정 값을 그대로 쓰는 명령으로 접속하니 성공했다 → 컨테이너는 정상이고 손으로 입력한 값이 달랐던 것으로 판단했다. 무엇이 달랐는지(입력기 상태, 다른 값 입력 등)는 확인하지 않았다.
  - 작성 단계에서 새 블록을 `volumes:` 아래에 두고, 들여쓰기를 한 단계 깊게 하고, DB 이름의 `_test`를 빠뜨렸는데 실행 전 리뷰에서 고쳤다. `build.gradle`에는 테스트 블록이 두 개가 됐다가 하나로 정리했다.
- 알아 둘 것:
  - 테스트용 컨테이너는 볼륨이 없어, 컨테이너를 지우면 데이터도 사라진다. 테스트 데이터는 보관하지 않으므로 의도한 것이다.
  - 테스트용 DB의 위치는 `docker-compose.yml`의 블록 하나와 `application.yaml`의 `test` 문서 한 곳에만 적혀 있다. 나중에 방식을 바꿔도(예: M9 후보인 "테스트할 때 DB를 자동으로 띄우기") 이 두 곳만 고치면 된다.
- M0 완료 기준 점검: `docker compose up -d` 후 서버 실행과 `/health` 200 확인, `./gradlew test` 통과, DB 비밀번호는 저장소에 없음(`.env`는 제외, 올라간 파일에는 참조와 견본 값만).
- 다음에 할 일: M1-1 — 사용자와 역할(`users`, `user_roles`) 엔티티를 만든다.

## 2026-12-12 · M1-1 구간 ① 테이블 자동 생성 설정과 User 엔티티
- 한 일:
  - 테이블 자동 생성 설정(`ddl-auto`)을 프로필별로 정했다. 공통 문서에는 적지 않고, local은 `update`, test는 `create`. local의 대안은 `create`였는데, 서버를 켤 때마다 데이터가 사라져 고르지 않았다.
  - `application.yaml`의 local, test 문서에 `jpa` 설정(`ddl-auto`, `show-sql`, `format_sql`)을 추가했다.
  - `user` 패키지에 `User` 엔티티를 만들었다(역할 제외). 필드는 `id`, `username`, `passwordHash`, `displayName`, `createdAt`. setter는 없고, `passwordHash`의 getter는 만들지 않았다(M4에서 필요할 때 추가).
- 확인한 것:
  - `./gradlew bootRun`: 프로필 `local`, 접속 주소 `jdbc:mysql://127.0.0.1:3308/sfas`. 콘솔에 `create table users`가 찍혔고 컬럼 5개의 타입·길이·NOT NULL, `username`의 UNIQUE, `id`의 `auto_increment`가 PLAN 5.2와 일치했다. 서버가 `Started`까지 갔다.
  - `./gradlew test`가 BUILD SUCCESSFUL.
  - IntelliJ의 실행 버튼으로 `contextLoads`를 돌렸을 때 프로필 `test`, 접속 주소 `jdbc:mysql://127.0.0.1:3309/sfas_test`. `drop table if exists users` 뒤에 `create table users`가 실행됐다. M0-4에서 미뤄 둔 확인이다.
  - `docker compose ps`에 컨테이너가 두 줄(`3308->3306`, `3309->3306`). `docker stats --no-stream`에서 메모리는 테스트용 548.4MiB, 개발용 440.7MiB.
- 확인하지 않은 것:
  - DB에 직접 접속해 `SHOW CREATE TABLE users`로 보는 확인. 실행된 SQL을 콘솔에서 본 것으로 대신했다.
  - `User`를 실제로 저장하고 조회하는 것. 구간 ③의 테스트에서 한다.
- 배운 것:
  - `application.yaml`은 `---`로 나뉜 세 문서다. Spring은 공통 문서에 프로필이 맞는 문서 하나를 합쳐 읽는다. 서버 실행은 공통 + local, 테스트는 공통 + test.
  - `update`는 없는 테이블과 컬럼을 추가만 하고, `create`는 지우고 새로 만든다.
  - 엔티티는 테이블 한 행에 대응하는 클래스다. `@Column`의 `nullable`, `unique`, `length`가 각각 NOT NULL, UNIQUE, VARCHAR 길이가 된다. 필드 `passwordHash`는 컬럼 `password_hash`가 된다.
  - getter의 반환 타입은 필드의 타입과 같아야 한다. 필드는 괄호 없이 이름만 쓰고, 괄호를 붙이면 메서드 호출이 된다.
  - 긴 오류 로그는 맨 아래의 `Caused by`부터 본다. `WARNING`은 실패가 아니고, 실패는 `BUILD FAILED`로 나온다.
  - 테스트를 돌리는 방법은 터미널과 IntelliJ 실행 버튼 두 가지다. IntelliJ는 테스트를 Gradle에게 맡겨 실행하므로(출력의 `:test --tests ...`) `build.gradle`의 test 프로필 설정이 적용된다. 프로필 줄과 접속 주소 줄이 그 증거다.
  - 서버와 테스트는 맥에서 실행되고, 도커 안에서 도는 것은 MySQL뿐이다. `secure-financial-approval`은 컨테이너가 아니라 묶음 이름이고, 그 안에 컨테이너가 두 개 있다. 둘은 `docker compose up -d` 뒤 계속 켜져 있다.
  - `PORTS`의 `3308->3306`은 맥의 3308번이 컨테이너 안의 3306번으로 이어진다는 뜻이다.
- 문제가 있었다면:
  - `docker compose up -d`와 `./gradlew bootRun`이 실패했다 → Docker Desktop이 꺼져 있어 MySQL 컨테이너가 없었고, 서버는 `Connection refused`로 멈췄다 → Docker Desktop을 켜고 다시 실행했다 → 두 컨테이너가 Running이고 서버가 `Started`까지 갔다.
  - `docker compose ps`가 `zsh: parse error`로 실패했다 → 복사해 둔 터미널 출력이 터미널에 붙여 넣어져 명령과 한 덩어리가 됐다 → 명령만 다시 입력했다 → 컨테이너 두 줄이 출력됐고, `git status`에서 바뀐 파일이 없는 것도 확인했다.
  - 작성 단계에서 `getCreatedAt()`의 반환 타입을 `String`으로, `return` 뒤를 `createdAt()`으로 적었고, `getDisplayName`을 `getDisplayname`으로 적었는데 실행 전 리뷰에서 고쳤다.
- 알아 둘 것:
  - `update`는 컬럼을 지우거나 길이·제약을 바꾸지 않는다. 엔티티를 고쳤는데 개발 DB가 예전 그대로면 `docker compose down -v`로 비우고 다시 띄운다.
  - UNIQUE 제약의 이름(`UKr43af...`)은 Hibernate가 자동으로 붙였다. 이름을 직접 붙일지는 M1-3에서 정한다.
  - 서버 실행 때 `spring.jpa.open-in-view` 경고가 나온다. M2에서 다룬다.
  - IntelliJ 설정에서 테스트 실행 주체를 Gradle이 아닌 것으로 바꾸면 test 프로필이 적용되지 않을 수 있다.
  - 작업 전에 Docker Desktop이 켜져 있는지 본다. 작업을 마치면 `docker compose stop`으로 끌 수 있고, 개발용 DB의 데이터는 남는다.
  - 터미널 출력을 복사하기 전에 `⌘ + K`로 화면을 비우면 필요한 부분만 남는다.
- 다음에 할 일: M1-1 구간 ② — `Role` enum을 만들고 `User`에 `user_roles` 매핑을 추가한다.

## 2026-12-12 · M1-1 구간 ② Role enum과 user_roles 매핑
- 한 일:
  - `Role` enum을 만들었다. 값은 `REQUESTER`, `APPROVER`, `AUDITOR`. Java나 Spring에 있던 것이 아니라 PLAN 3.1의 역할을 옮겨 직접 정한 이름이다.
  - `User`에 `Set<Role> roles` 필드를 추가하고 별도 테이블 `user_roles`에 저장되게 했다(`@ElementCollection`, `@CollectionTable`). 사용자를 읽을 때 역할도 함께 읽는다(`FetchType.EAGER`).
  - 역할을 넣는 `addRole`과, 복사본을 돌려주는 `getRoles`를 추가했다.
  - `roles` 필드에 `@JdbcTypeCode(SqlTypes.VARCHAR)`를 붙였다(아래 문제 참고).
- 확인한 것:
  - `./gradlew bootRun`에서 실행된 SQL: `user_id bigint not null`, `role varchar(20) not null check ((role in ('REQUESTER','APPROVER','AUDITOR')))`, `primary key (user_id, role)`, `foreign key (user_id) references users (id)`. 타입, 복합 PK, FK가 PLAN 5.2와 일치한다.
  - `./gradlew test`가 BUILD SUCCESSFUL.
  - 테스트 DB에서 `SHOW TABLES` 결과가 `user_roles`, `users`.
- 확인하지 않은 것:
  - 역할을 가진 사용자를 실제로 저장하고 조회하는 것. 구간 ③의 테스트에서 한다.
  - CHECK 제약이 목록에 없는 값을 실제로 거부하는지.
  - 테스트 DB의 `role` 컬럼 정의. 테이블 목록만 봤다.
- 배운 것:
  - enum은 정해진 값만 가질 수 있는 타입이다. 값은 `Role.APPROVER`처럼 쓰고, 목록에 없는 값은 컴파일 단계에서 걸린다.
  - 컬럼 하나에는 값을 하나만 넣을 수 있어, 한 사용자의 역할 여러 개는 별도 테이블에 한 줄씩 저장한다. Java에서는 `Set` 필드 하나로 표현한다. `Set`은 같은 값이 두 번 들어가지 않는다.
  - `EnumType.STRING`은 enum을 이름 글자로 저장한다. 순번으로 저장하면 값이 중간에 추가될 때 기존 데이터의 뜻이 바뀐다.
  - CHECK 제약은 컬럼에 넣을 수 있는 값을 DB가 제한하는 규칙이다.
  - `./gradlew test`는 성공하면 자세한 내용을 터미널에 보여 주지 않는다. 달라진 것은 DB에 직접 물어봐야 보인다.
- 문제가 있었다면:
  - [트러블슈팅] 설계와 다른 컬럼 타입
    - 문제 발견: 실행된 `create table user_roles`를 PLAN 5.2와 비교하니 `role`이 `VARCHAR(20)`이 아니라 `enum ('APPROVER','AUDITOR','REQUESTER')`였다. `length = 20`은 반영되지 않았다.
    - 원인 분석: 코드의 오류가 아니었다. Hibernate(7.4.15)가 MySQL에서는 `EnumType.STRING` 필드를 MySQL 고유의 `enum` 타입 컬럼으로 만든다.
    - 해결: 필드에 `@JdbcTypeCode(SqlTypes.VARCHAR)`를 붙였다. `update`는 이미 만들어진 컬럼의 타입을 바꾸지 않으므로 개발 DB의 `user_roles`를 `DROP TABLE`로 지우고 서버를 다시 실행했다.
    - 검증: 다시 실행된 SQL에서 `role varchar(20) not null`을 확인했다.
    - 함께 알게 된 것: Hibernate가 `check (role in (...))` 제약을 자동으로 붙인다. 그래서 역할을 추가할 때는 `Role`뿐 아니라 이 제약도 바꿔야 한다. "VARCHAR면 Java만 고치면 된다"는 처음 예상은 틀렸다. 값 추가 때 테이블을 손대야 한다는 점은 `enum` 타입과 같고, 차이는 설계와의 일치 여부와 표준 타입인지 여부다.
- 알아 둘 것:
  - CHECK 제약은 PLAN 5.2에 없던 것이다. 엉뚱한 역할 값을 DB가 한 번 더 막아 주므로 그대로 둔다. M8-2에서 "PLAN과 달라진 점"으로 정리한다.
  - M9에서 역할을 추가하면 개발 DB의 `user_roles`를 지우고 다시 만들어야 한다. 테스트 DB는 매번 새로 만들어 영향이 없다.
  - 앞으로 만들 enum 컬럼(상태, 결재 단계, 감사 로그의 행위 종류 등)에도 같은 표시가 필요하다.
  - FK 제약의 이름(`FKhfh9...`)은 Hibernate가 자동으로 붙였다.
- 다음에 할 일: M1-1 구간 ③ — `UserRepository`를 만들고 저장·조회 테스트를 쓴다. 시작 전에 DB 테스트 방식(`@DataJpaTest`와 `@SpringBootTest`)을 정한다.

## 2026-12-13 · M1-1 구간 ③ UserRepository와 저장·조회 테스트
- 한 일:
  - `UserRepository` 인터페이스를 만들었다. `JpaRepository<User, Long>`을 상속하고, 직접 선언한 메서드는 `Optional<User> findByUsername(String username)` 하나다.
  - DB 테스트 방식을 정했다. 저장소 테스트는 `@DataJpaTest`와 실제 MySQL(테스트용, 3309)로 한다. 시나리오 8·10은 M6-3과 M7에서 `@Transactional` 없는 `@SpringBootTest`로 하기로 했고, 아직 하지 않았다.
  - `application.yaml`의 test 문서에 `spring.test.database.replace: none`을 추가했다.
  - `UserRepositoryTest`를 만들고 테스트 두 개를 썼다. `save_assignsId`는 저장 뒤 id가 생기는지, `findByUsername_returnsUserWithRoles`는 역할 두 개(REQUESTER, APPROVER)를 가진 사용자를 저장한 뒤 로그인 ID로 다시 찾았을 때 역할이 그대로인지 본다. 두 번째 테스트는 저장과 조회 사이에 `TestEntityManager`로 flush와 clear를 한다.
- 확인한 것:
  - `UserRepository`를 추가한 뒤 `./gradlew test`가 BUILD SUCCESSFUL. `contextLoads`가 저장소까지 만들기 때문에, `findByUsername`이 `username` 필드로 해석됐다는 뜻이다.
  - 설정 없이 `@DataJpaTest`를 실행하면 실패한다. 로그에 `Replacing 'dataSource' DataSource bean with embedded version`이 찍히고, 마지막 `Caused by`는 `Failed to replace DataSource with an embedded database for tests`였다. 조건 리포트에는 `spring.test.database.replace=NON_TEST`가 기본값으로 잡혀 있었다.
  - `replace: none`을 넣은 뒤에는 `Replacing` 줄이 사라지고 `Database JDBC URL [jdbc:mysql://127.0.0.1:3309/sfas_test]`, `Database version: 8.4.11`, `insert into users`가 찍혔다. 테스트는 통과했다.
  - flush·clear를 넣기 전 두 번째 테스트에서 실행된 SQL은 `insert into users`와 `select ... from users where username=?` 두 개뿐이었다.
  - flush·clear를 넣은 뒤에는 `insert into users` 1번, `insert into user_roles` 2번, `select ... from users where username=?` 1번, `select ... from user_roles where user_id=?` 1번이 실행됐고 테스트는 통과했다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL.
  - 커밋할 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 같은 로그인 ID를 두 번 저장하면 유일 제약으로 거부되는지. PLAN 8.3의 테스트 목록에 있다.
  - 없는 로그인 ID로 찾으면 빈 `Optional`이 돌아오는지.
  - CHECK 제약이 목록에 없는 역할 값을 실제로 거부하는지(구간 ②에서 넘어온 항목).
  - 프로젝트에 내장 DB 라이브러리가 있을 때 오류 없이 그쪽으로 바뀌는 동작. 이 프로젝트에는 내장 DB가 없어 실패하는 쪽만 봤다.
- 배운 것:
  - `< >` 안에는 값이 아니라 타입 이름을 적는다. `Set<Role>`은 `Role`을 담는 Set이고, `JpaRepository<User, Long>`은 `User`를 다루며 그 id가 `Long`인 저장소다. 라이브러리 소스의 `T`, `ID`는 이 자리에 채운 타입으로 바꿔 읽는다.
  - `extends`는 저쪽에 선언된 메서드를 물려받는다는 뜻이다. `save`는 직접 만든 적이 없고 `JpaRepository`와 그 위의 인터페이스에서 물려받았다. 구현 코드는 Spring Data가 실행할 때 만든다.
  - `findBy` 뒤에 필드 이름을 붙이면 그 필드로 찾는 쿼리가 된다. 이름은 컬럼이 아니라 Java 필드 기준이다. 오타는 컴파일에서 걸리지 않고 실행할 때 걸린다.
  - `Optional<User>`는 찾으면 `User`가 들어 있고 못 찾으면 비어 있는 상자다.
  - `import`는 클래스 이름을, `import static`은 클래스 안의 static 메서드 하나를 가져온다. 그래서 `Assertions.assertThat(...)`을 `assertThat(...)`으로 쓴다. `HealthControllerTest`의 `get`, `status`도 같은 방식이었다.
  - `@DataJpaTest`는 엔티티와 저장소만 띄우고, 테스트 하나를 트랜잭션으로 감싸 끝나면 롤백한다. 기본 동작은 DB 연결을 내장 DB로 바꾸는 것이다.
  - JPA는 DB와 코드 사이에 메모리 작업 공간(영속성 컨텍스트)을 둔다. SQL은 모아 두었다가 보내고, 이미 들고 있는 id를 다시 조회하면 들고 있던 객체를 그대로 돌려준다. flush는 모아 둔 SQL을 지금 보내는 것이고, clear는 작업 공간을 비우는 것이다.
  - `users`의 INSERT만 flush 없이 바로 나간 것은 id를 DB가 매기기(`auto_increment`) 때문이다.
  - 긴 오류 로그는 같은 메시지가 겹겹이 반복된 것이고, 마지막 `Caused by`가 원인이다. 이번에는 그 메시지에 해결 방법(`replace` 값 조정)까지 적혀 있었다.
  - `docker compose up -d`는 `docker-compose.yml`에 적힌 컨테이너를 백그라운드로 켠다. `-d`가 없으면 터미널을 붙잡는다.
- 문제가 있었다면:
  - [트러블슈팅] 통과했지만 DB를 거치지 않은 테스트
    - 문제 발견: 역할 두 개를 넣고 저장한 뒤 `findByUsername`으로 다시 찾는 테스트가 통과했다. 그런데 실행된 SQL을 보니 `user_roles`에 대한 INSERT도 SELECT도 없었다.
    - 원인 분석: `save`한 객체가 메모리 작업 공간에 남아 있었다. 조회는 `users`만 읽었고, JPA는 같은 id의 객체를 이미 들고 있어 그 객체를 그대로 돌려줬다. `getRoles()`가 돌려준 것은 DB의 값이 아니라 테스트가 방금 넣은 값이었다. `user_roles`의 INSERT는 대기하다가 테스트가 끝날 때 롤백으로 사라졌다. 매핑이 틀렸어도 통과했을 테스트였다.
    - 해결: 저장과 조회 사이에 `em.flush()`와 `em.clear()`를 넣었다.
    - 검증: 다시 실행한 SQL에서 `insert into user_roles` 2번과 `select ... from user_roles where user_id=?` 1번을 확인했고, 테스트가 통과했다.
    - 함께 알게 된 것: 테스트가 통과했다는 사실만으로는 DB를 거쳤는지 알 수 없다. 실행된 SQL을 봐야 한다. PLAN 1.5에 적어 둔 테스트 트랜잭션의 함정과 같은 종류의 문제다.
  - `@DataJpaTest`를 처음 실행했을 때 `Failed to replace DataSource with an embedded database for tests`로 실패했다 → `@DataJpaTest`가 MySQL 연결을 내장 DB로 바꾸려 했는데 프로젝트에 내장 DB가 없었다 → test 문서에 `spring.test.database.replace: none`을 추가했다 → 접속 주소가 3309의 `sfas_test`로 찍히고 테스트가 통과했다.
  - 작성 단계에서 예시 코드의 가상 클래스 `Book`을 그대로 옮겨 적어 IntelliJ가 `java.awt.print.Book`을 자동으로 import했고, `findByUsername`을 `findByIsername`으로, `replace: none`을 `replace: any, none etc`로 적었고, `save` 호출을 두 줄 넣었다. 모두 리뷰에서 고쳤다.
- 알아 둘 것:
  - `replace: none`은 test 문서에 있어 앞으로 만들 `@DataJpaTest` 전부에 적용된다. 테스트 클래스마다 따로 붙일 필요가 없다.
  - 저장한 뒤 다시 읽어 확인하는 저장소 테스트에는 flush와 clear를 넣는다. M1-2~M1-4의 테스트도 같다.
  - Spring Boot 4에서 `@DataJpaTest`는 `org.springframework.boot.data.jpa.test.autoconfigure`, `TestEntityManager`는 `org.springframework.boot.jpa.test.autoconfigure` 패키지에 있다. 인터넷 글의 `...test.autoconfigure.orm.jpa` 경로는 예전 것이다.
  - 전체 테스트를 돌리면 DB 연결 묶음이 두 개(`HikariPool-1`, `HikariPool-2`) 만들어진다. 전체를 띄우는 테스트와 JPA 부분만 띄우는 테스트의 구성이 달라서다.
  - `JpaRepository`는 `delete...` 메서드도 물려준다. 삭제하지 않는다는 규칙(R10)은 지금은 삭제 API를 만들지 않는 것으로 지킨다. 감사 로그 저장소는 M1-4에서 저장과 조회만 두는 방식으로 만든다.
  - 테스트의 `"not-a-real-hash"`는 NOT NULL을 채우는 가짜 값이다. 실제 해시는 M4에서 다룬다.
- 다음에 할 일: M1-1 구간 ④ — 같은 로그인 ID를 두 번 저장하면 실패하는 테스트를 `UserRepositoryTest`에 추가한다. 통과하면 M1-1의 완료 여부를 정한다.

## 2026-12-13 · M1-1 구간 ④ 로그인 ID 중복 테스트
- 한 일:
  - `UserRepositoryTest`에 `save_duplicateUsername_fails` 테스트를 추가했다. 로그인 ID가 같은 사용자 두 명을 차례로 `saveAndFlush`하고, 두 번째에서 `DataIntegrityViolationException`이 나는지 본다.
- 확인한 것:
  - 이 테스트만 실행했을 때 `insert into users`가 2번 나간 뒤 `ErrorCode: 1062, SQLState: 23000`, `Duplicate entry 'requester1' for key 'users.UKr43af...'`가 찍혔고, 테스트는 통과했다.
  - 오류에 나온 키 이름은 테이블을 만들 때 실행된 `add constraint UKr43af... unique (username)`의 제약 이름과 같다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL.
  - 커밋할 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 없는 로그인 ID로 찾으면 빈 `Optional`이 돌아오는지.
  - CHECK 제약이 목록에 없는 역할 값을 실제로 거부하는지(구간 ②에서 넘어온 항목).
  - 두 번째 사용자의 로그인 ID가 다를 때 이 테스트가 실패하는 것. 작성 중에 그렇게 적은 적은 있지만 실행하지 않고 고쳤다.
- 배운 것:
  - 로그인 ID 중복을 막는 주체는 Java 코드가 아니라 DB의 유일 제약이다. 코드에 중복 검사가 없어도 DB가 두 번째 INSERT를 거부한다.
  - 예외가 나야 통과하는 테스트는 `assertThatThrownBy(() -> ...)`로 쓴다. `() -> 코드`는 코드를 지금 실행하지 않고 건네주는 표기다. 그냥 적으면 테스트가 그 자리에서 예외로 끝나 확인할 수 없다.
  - `saveAndFlush`는 저장하고 곧바로 DB로 보낸다.
  - DB의 제약 위반은 Spring에서 `DataIntegrityViolationException`으로 올라온다.
  - 로그의 `WARN`이 항상 문제는 아니다. 이번의 `Duplicate entry`는 테스트가 기대한 거부였다.
- 문제가 있었다면:
  - 작성 단계에서 두 번째 사용자의 로그인 ID를 `requester2`로 적었는데 실행 전 리뷰에서 `requester1`로 고쳤다. 서로 다른 ID면 둘 다 저장되어 예외가 나지 않는다.
- 알아 둘 것:
  - M4의 회원가입에서 "이미 있는 로그인 ID"를 거절할 때, 이 예외가 마지막 방어선이 된다. 가입 전에 미리 조회해 확인하더라도 두 요청이 동시에 들어오면 조회만으로는 막지 못한다.
  - 유일 제약의 이름은 여전히 Hibernate가 자동으로 붙인 것이다. 이름을 직접 붙일지는 M1-3에서 정한다.
- 다음에 할 일: M1-1의 완료 여부를 정한다. 완료라면 M1-2 — 집행 요청 엔티티(상태 enum, 금액 `long`)를 만든다.

## 2026-12-13 · M1-2 구간 ① 요청 상태와 집행 구분 enum
- 한 일:
  - `expenditure` 패키지를 만들었다. PLAN에 없던 이름이라 이번에 정했다. `request`로 하지 않은 것은 나중에 나올 HTTP 요청과 헷갈리지 않게 하기 위해서다.
  - `RequestStatus` enum을 만들었다. 값은 PLAN 4.1의 `DRAFT`, `SUBMITTED`, `APPROVED`, `REJECTED`, `CANCELED`.
  - `ExpenditureCategory` enum을 만들었다. 값은 PLAN 5.2의 `GOODS`, `SERVICE`, `TRAVEL`, `ETC`.
- 확인한 것:
  - 두 enum을 추가한 뒤 전체 `./gradlew test`가 BUILD SUCCESSFUL.
  - 커밋할 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 두 enum이 테이블 컬럼으로 저장되는 것. 아직 어디서도 쓰지 않는다. 구간 ②와 ③에서 한다.
- 배운 것:
  - expenditure는 집행(예산을 쓰는 것)이라는 뜻이다. `expenditure_requests`는 집행 요청을 담는 테이블이다.
  - 두 enum은 `Role`과 같은 모양이다. 정해진 값만 나열한다.
- 문제가 있었다면: 없음.
- 알아 둘 것:
  - 엔티티에서 이 enum들을 필드로 쓸 때 `@Enumerated(EnumType.STRING)`과 `@JdbcTypeCode(SqlTypes.VARCHAR)`를 함께 붙인다. 이유는 M1-1 구간 ②의 트러블슈팅에 있다.
  - `RequestStatus`는 값만 가진다. 어떤 상태에서 어떤 상태로 갈 수 있는지(PLAN 4.3)는 M3-1에서 엔티티에 넣는다.
- 다음에 할 일: M1-2 구간 ② — `expenditure` 패키지에 `ExpenditureRequest` 엔티티를 만든다. 시작 전에 작성자 필드를 `User`를 가리키는 연관관계로 둘지 정한다.

## 2026-12-13 · M1-2 구간 ② ExpenditureRequest 엔티티
- 한 일:
  - `ExpenditureRequest` 엔티티를 만들었다. 테이블은 `expenditure_requests`, 필드는 `id`, `requester`, `title`, `amount`, `reason`, `category`, `status`, `submittedAt`, `createdAt`, `updatedAt`.
  - 작성자 필드를 `User`를 가리키는 연관관계(`@ManyToOne`, 지연 로딩)로 두기로 정했다. 대안은 id 숫자만 저장하는 것이었다. PLAN 5.2가 외래 키를 요구하고, 외래 키가 있어야 없는 사용자가 작성한 요청을 DB가 막는다.
  - `amount`에 `@Column(check = @CheckConstraint(constraint = "amount > 0"))`을 붙였다.
  - 생성자는 작성자, 제목, 집행 구분, 금액, 사유를 받는다. 상태는 받지 않고 항상 `DRAFT`로 시작한다(R11, PLAN 4.3의 T1).
  - getter 10개를 IntelliJ의 생성 기능으로 만들었다. setter는 만들지 않았다.
  - `User.java`의 import 순서가 IntelliJ의 임포트 최적화로 바뀌었다. 동작은 그대로다.
- 확인한 것:
  - `./gradlew bootRun`에서 실행된 `create table expenditure_requests`의 컬럼이 PLAN 5.2와 일치한다: `id bigint not null auto_increment`, `requester_id bigint not null`, `title varchar(100) not null`, `category varchar(20) not null`, `amount bigint not null check ((amount > 0))`, `reason varchar(1000) not null`, `status varchar(20) not null`, `submitted_at datetime(6)`, `created_at datetime(6) not null`, `updated_at datetime(6) not null`. `version`은 M7에서 넣기로 해서 없다.
  - 이어서 `alter table expenditure_requests add constraint FKptcu17... foreign key (requester_id) references users (id)`가 실행됐다.
  - `category`와 `status`는 처음부터 `varchar(20)`으로 만들어졌고, 값 목록을 제한하는 CHECK가 자동으로 붙었다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL. 테스트 보고서에서 5 tests, 0 failures를 확인했다.
  - `git diff`로 `User.java`의 변경이 import 두 줄의 위치 이동뿐임을 확인했다.
  - 커밋할 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 요청을 실제로 저장하고 다시 읽는 것. 구간 ③의 테스트에서 한다.
  - `amount`의 CHECK가 0 이하의 값을 실제로 거부하는지, 외래 키가 없는 사용자 id를 실제로 거부하는지.
  - `createdAt`, `updatedAt`이 자동으로 채워지는지.
  - 테스트 DB에 만들어진 테이블의 정의. 개발 DB의 SQL만 봤다.
- 배운 것:
  - `long`은 숫자 값 그 자체라 `null`이 될 수 없고, `Long`은 숫자를 담은 객체라 `null`이 될 수 있다. 반드시 있어야 하는 값은 `long`, 없을 수 있거나 `< >` 안에 넣어야 하는 값은 `Long`을 쓴다. `Long`끼리는 `==`가 아니라 `equals`로 비교한다.
  - `@ManyToOne`은 요청 여러 건이 사용자 한 명을 가리킨다는 표시다. Java에서는 `User` 객체를 들고 있지만 DB에는 그 id만 `requester_id`에 저장되고 외래 키가 걸린다.
  - `@Column`을 붙이지 않은 필드는 NULL이 허용된다. `submittedAt`은 제출 전에 비어 있어야 해서 일부러 붙이지 않았다.
  - `@UpdateTimestamp`는 저장하거나 수정할 때마다 그 시각으로 갱신한다.
  - JPA는 행을 읽을 때 빈 객체를 먼저 만들기 때문에 인자 없는 생성자가 필요하다. `protected`로 두면 코드에서 내용 없는 객체를 만들 수 없다.
  - `./gradlew test`는 `src/test/java`의 테스트를 전부 찾아 실행한다. Gradle이 진행을 맡고, JUnit이 `@Test` 메서드를 실행하고, Spring이 필요한 부품을 띄우고, AssertJ가 값을 판정한다. 테스트를 쓰지 않은 코드는 컴파일만 확인된다.
  - 테스트 보고서는 `build/reports/tests/test/index.html`에 만들어지고, 터미널에서 `open` 명령으로 연다.
  - `git diff 파일경로`는 그 파일에서 바뀐 줄을 보여 준다.
- 문제가 있었다면:
  - 작성 단계에서 `LocalDateTime`을 입력하다 자동 완성으로 `org.springframework.cglib.core.Local` import가 들어갔는데 리뷰에서 지웠다.
  - `git status`에 예상하지 않은 `User.java` 수정이 보였다 → `git diff`로 내용을 확인했다 → import 두 줄의 위치만 바뀐 것이었다 → 되돌리지 않고 함께 커밋했다.
- 알아 둘 것:
  - `category`와 `status`의 CHECK는 PLAN 5.2에 없던 추가분이다. M9에서 상태 `REVIEWED`를 넣으면 이 제약도 바꿔야 한다. M8-2에서 "PLAN과 달라진 점"으로 정리한다.
  - 금액의 상한(100억 원)은 DB가 아니라 M2-4의 입력 검증에 둔다.
  - 외래 키 제약의 이름은 Hibernate가 자동으로 붙였다.
  - M5의 소유권 검사에서 작성자 id와 행위자 id를 비교할 때 `equals`를 쓴다.
- 다음에 할 일: M1-2 구간 ③ — `expenditure` 패키지에 `ExpenditureRequestRepository`를 만들고, 요청을 저장한 뒤 다시 읽는 테스트를 쓴다.


## 2026-12-19 · M1-2 구간 ③ ExpenditureRequestRepository와 저장·조회 테스트
- 한 일:
  - `expenditure` 패키지에 `ExpenditureRequestRepository`를 만들었다. `JpaRepository<ExpenditureRequest, Long>`을 상속하고 직접 만든 메서드는 없다. 조회 메서드는 M2에서 필요할 때 추가한다.
  - 테스트 쪽에 `expenditure` 패키지를 만들고 `ExpenditureRequestRepositoryTest`를 썼다. 테스트는 두 개다.
    - `save_assignsIdAndStartsAsDraft`: 저장하면 id가 생기고 상태가 `DRAFT`다.
    - `findById_returnsSavedRequest`: 저장하고 `flush`, `clear`를 한 뒤 다시 읽으면 제목, 금액, 집행 구분, 작성자 id가 저장한 값과 같다. `submittedAt`은 비어 있고 `createdAt`, `updatedAt`은 채워져 있다.
- 확인한 것:
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL. 테스트 보고서에서 7 tests, 0 failures를 확인했다(`ExpenditureRequestRepositoryTest` 2, `UserRepositoryTest` 3, `HealthControllerTest` 1, `SecureFinancialApprovalApplicationTests` 1).
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - `status`를 DB에서 다시 읽은 값. `DRAFT` 확인은 저장 직후의 객체로만 했다. `reason`도 다시 읽어 비교하지 않았다.
  - `amount`의 CHECK가 0 이하의 값을 실제로 거부하는지, 외래 키가 없는 사용자 id를 실제로 거부하는지.
  - `updatedAt`이 수정할 때 갱신되는지. 채워져 있다는 것만 봤다.
- 배운 것:
  - 요청보다 작성자를 먼저 저장해야 한다. `requester_id`에 넣을 id가 있어야 하기 때문이다.
  - 다시 읽은 요청의 작성자와 처음 만든 `requester`는 같은 사람이지만 다른 객체다. 메모리를 비우고 새로 읽었기 때문이다. 그래서 객체가 아니라 id끼리 비교한다.
  - 작성자는 지연 로딩이지만 `getRequester().getId()`는 쓸 수 있다. id는 `requester_id` 컬럼에서 이미 읽은 값이다.
  - `1_500_000L`의 밑줄은 자릿수를 읽기 쉽게 하는 표기이고 값은 그대로다.
- 문제가 있었다면:
  - 처음 실행한 `./gradlew test`에서 7개 중 6개가 실패했다. 새 테스트뿐 아니라 지난번에 통과하던 `UserRepositoryTest`와 `contextLoads`도 실패했고, DB를 쓰지 않는 `HealthControllerTest`만 통과했다 → 가장 아래 원인은 `HibernateException at DialectFactoryImpl`이었다. 실패한 테스트의 공통점이 DB 연결이라 새 코드가 아니라 테스트 DB 연결 문제로 봤다 → 컨테이너 상태는 기록하지 못했다 → 다시 실행해 7개가 모두 통과했다.
- 알아 둘 것:
  - 테스트 여러 개가 같은 `IllegalStateException`으로 한꺼번에 실패하면 맨 처음 실패한 테스트의 가장 아래 `Caused by`를 본다. 나머지는 Spring이 실패한 설정을 다시 시도하지 않아서 생긴 것이다.
  - `mysql-test` 컨테이너는 볼륨이 없어 띄울 때마다 DB를 새로 준비한다. 띄운 직후에는 잠시 접속이 안 될 수 있다.
  - 두 테스트가 같은 로그인 ID `requester1`을 쓰지만 충돌하지 않는다. `@DataJpaTest`가 테스트마다 끝에서 롤백한다.
- 다음에 할 일: M1-2 구간 ④ — `ExpenditureRequestRepositoryTest`에 금액 0으로 저장하면 예외가 나는 테스트를 쓴다. `UserRepositoryTest`의 `save_duplicateUsername_fails`와 같은 모양이다. 같은 구간에서 `status`를 다시 읽어 확인하는 줄도 넣는다.


## 2026-12-19 · M1-2 구간 ④ 금액 CHECK 위반 테스트
- 한 일:
  - `ExpenditureRequestRepositoryTest`에 `save_zeroAmount_fails`를 추가했다. 금액이 0인 요청을 `saveAndFlush`하면 `DataIntegrityViolationException`이 나는지 확인한다.
  - `findById_returnsSavedRequest`에 다시 읽은 요청의 상태가 `DRAFT`인지 확인하는 줄을 추가했다.
  - 외래 키가 없는 사용자 id를 거부하는지는 테스트하지 않기로 했다. 지금의 `User`는 id를 직접 정할 수 없어, DB에 없는 사용자를 작성자로 넣으려면 새 기능을 배워야 한다. 얻는 것에 비해 드는 것이 크다고 봤다.
- 확인한 것:
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL. 테스트 보고서에서 8 tests, 0 failures를 확인했다(`ExpenditureRequestRepositoryTest` 3, `UserRepositoryTest` 3, `HealthControllerTest` 1, `SecureFinancialApprovalApplicationTests` 1).
  - 금액 0인 요청의 저장을 테스트 DB가 거부했고, 그 예외가 `DataIntegrityViolationException`이었다. 구간 ②에서 `create table` 문장으로만 본 `amount > 0`이 실제로 동작한다.
  - `status`가 DB에 저장됐다가 다시 읽혀도 `DRAFT`다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 음수 금액. 0만 시험했다.
  - 외래 키가 없는 사용자 id를 실제로 거부하는지.
  - `reason`을 다시 읽은 값, `updatedAt`이 수정할 때 갱신되는지.
- 배운 것:
  - `DataIntegrityViolationException`은 DB가 정해 둔 제약(NOT NULL, UNIQUE, 외래 키, CHECK)을 어기는 데이터라서 저장이 거부됐다는 예외다. 거부하는 것은 MySQL이고, Spring이 MySQL의 오류를 이 예외로 바꿔 던진다.
  - `isInstanceOf`로 예외의 종류까지 지정하는 것은 오타나 접속 실패로 난 예외가 통과하지 않게 하기 위해서다.
  - Java 쪽에는 금액을 막는 코드가 아직 없다. 생성자는 0을 그대로 받는다. 지금 0원을 막는 것은 DB의 CHECK뿐이다.
  - `saved`는 저장 직후 메모리에 있던 객체이고 `request`는 DB에서 다시 읽은 객체다. DB에 들어간 값을 확인하려면 다시 읽은 쪽에 물어야 한다.
- 문제가 있었다면: 없음.
- 알아 둘 것:
  - 구간 ③에서 기록하지 못한 컨테이너 상태의 보충: 이날 22시 39분의 `docker compose ps`에서 `mysql`, `mysql-test` 모두 `Created 9 days ago`, `Up 2 hours`였다. 구간 ③의 첫 실패는 20시 24분의 성공 직전이었다. 실패 당시의 상태를 직접 본 것은 아니다.
  - M2-4에서 입력 검증이 400으로 먼저 걸러내면, DB의 CHECK는 검증을 거치지 않은 값에 대한 마지막 방어선으로 남는다.
  - M7-3에서 `(request_id, step)` 유일 제약 위반도 이 예외로 나타날 것으로 예상한다. 그때 직접 확인한다.
- 다음에 할 일: M1-2의 완료 여부를 정한다. 완료라면 M1-3 — 결재 결정 엔티티와 `(request_id, step)` 유일 제약을 만든다.


## 2026-12-19 · M1-3 구간 ① 결재 단계와 결정 결과 enum
- 한 일:
  - M1-2를 완료로 정했다. 확인하지 않고 남긴 것(음수 금액, 외래 키 거부, `reason` 재조회, `updatedAt` 갱신)은 M1-2 구간 ④의 기록에 있다.
  - `approval` 패키지를 만들었다. PLAN에 없던 이름이라 이번에 정했다. 결재에 관한 것을 모으는 패키지이고 `user`, `expenditure`와 같은 층이다.
  - `ApprovalStep` enum을 만들었다. 값은 PLAN 5.2의 `APPROVAL` 하나다.
  - `DecisionResult` enum을 만들었다. 값은 PLAN 5.2의 `APPROVED`, `REJECTED`.
- 확인한 것:
  - 두 enum을 main으로 옮긴 뒤 전체 `./gradlew test`가 BUILD SUCCESSFUL.
  - `git status`에 새 폴더 `src/main/java/io/github/drugjangsu/sfas/approval/` 하나만 보였다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 두 enum이 테이블 컬럼으로 저장되는 것. 아직 어디서도 쓰지 않는다. 구간 ②와 ③에서 한다.
  - 이번 실행들의 테스트 보고서. 테스트를 추가하지 않아 열어 보지 않았다.
- 배운 것:
  - enum의 중괄호 안에는 그 자리에 올 수 있는 값의 목록을 적는다. 다른 enum의 이름을 적는 곳이 아니다.
  - 값이 하나뿐인 `step`도 enum으로 둔다. M9에서 검토 단계가 생기면 `REVIEW` 값 하나만 추가하면 된다(PLAN 2.5, 4.5).
  - 결정 결과에 `RequestStatus`를 다시 쓰지 않는다. 그렇게 하면 결정 결과 자리에 `DRAFT`나 `CANCELED`도 넣을 수 있게 된다. 값이 둘뿐인 enum을 따로 두면 타입이 그것을 막는다.
  - `src/main`은 서버를 이루는 코드, `src/test`는 그것을 검사하는 코드다. 테스트 코드는 main의 클래스를 쓸 수 있지만 main의 코드는 test의 클래스를 볼 수 없다.
- 문제가 있었다면:
  - 커밋 전 `git status`에 새 폴더가 `src/test/java/.../approval/`로 보였다 → 패키지를 main이 아니라 test 쪽에 만든 것이었다. 두 enum을 아직 아무도 쓰지 않아 테스트는 통과했다 → `mkdir -p`로 main 쪽 폴더를 만들고 `mv`로 두 파일을 옮긴 뒤 `rmdir`로 test 쪽 빈 폴더를 지웠다. `package` 줄은 같아서 고치지 않았다 → `ls`로 두 파일의 위치를, 다시 돌린 `./gradlew test`의 BUILD SUCCESSFUL을, `git status`의 경로가 `src/main/...`으로 바뀐 것을 확인했다.
  - `DecisionResult`의 값을 처음에 `Role, RequestStatus`로 적었다. 컴파일은 되지만 뜻이 틀려 리뷰에서 `APPROVED`, `REJECTED`로 고쳤다.
  - `./gradlew test`가 한 번 19초 동안 완료된 테스트 0개인 채로 진행되지 않아 `Ctrl + C`로 중단했다. 곧바로 다시 실행하니 3초에 BUILD SUCCESSFUL이었다. 원인은 확인하지 못했다.
- 알아 둘 것:
  - 프로젝트 창에서 `main`과 `test` 아래의 `sfas` 폴더는 모양이 같다. 새 파일을 만들 때 어느 쪽을 우클릭했는지 확인한다.
  - 그대로 커밋했다면 구간 ②에서 main의 엔티티가 이 enum들을 찾지 못해 컴파일 오류가 났을 것이다.
  - 엔티티에서 이 enum들을 필드로 쓸 때 `@Enumerated(EnumType.STRING)`과 `@JdbcTypeCode(SqlTypes.VARCHAR)`를 함께 붙인다. 이유는 M1-1 구간 ②의 트러블슈팅에 있다.
- 다음에 할 일: M1-3 구간 ② — `approval` 패키지(main)에 `ApprovalDecision` 엔티티를 만든다. 시작 전에 `(request_id, step)` 유일 제약의 이름을 직접 붙일지 정한다(M1-1 구간 ④에서 미룬 결정).


## 2026-12-19 · M1-3 구간 ② ApprovalDecision 엔티티
- 한 일:
  - `approval` 패키지에 `ApprovalDecision` 엔티티를 만들었다. 테이블은 `approval_decisions`, 필드는 `id`, `request`, `step`, `decider`, `decision`, `comment`, `decidedAt`.
  - `(request_id, step)` 유일 제약에 이름 `uk_approval_decisions_request_step`을 직접 붙이기로 정했다. 대안은 Hibernate가 이름을 붙이게 두는 것이었다. 제약을 어겼을 때 오류에 이 이름이 나와 무엇을 어겼는지 알 수 있게 하려는 것이다. M1-1 구간 ④에서 미룬 결정이다.
  - `request`와 `decider`를 `@ManyToOne`(지연 로딩)으로 두었다.
  - 모든 컬럼에 `updatable = false`를 붙이고 setter를 만들지 않았다. 결정은 한 번 쓰면 고치지 않는다.
  - getter 7개를 IntelliJ의 생성 기능으로 만들었다.
- 확인한 것:
  - `./gradlew bootRun`에서 실행된 `create table approval_decisions`의 컬럼이 PLAN 5.2와 일치한다: `id bigint not null auto_increment`, `request_id bigint not null`, `step varchar(20) not null`, `decider_id bigint not null`, `decision varchar(20) not null`, `comment varchar(500)`, `decided_at datetime(6) not null`.
  - 이어서 `add constraint uk_approval_decisions_request_step unique (request_id, step)`, `decider_id`에서 `users (id)`로 가는 외래 키, `request_id`에서 `expenditure_requests (id)`로 가는 외래 키가 실행됐다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL.
  - `git status`에 새 파일 `src/main/java/io/github/drugjangsu/sfas/approval/ApprovalDecision.java` 하나만 보였다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 결정을 실제로 저장하고 다시 읽는 것, 같은 `(request_id, step)`을 두 번 저장하면 거부되는 것. 구간 ③의 테스트에서 한다.
  - `decidedAt`이 자동으로 채워지는지.
  - 테스트 DB에 만들어진 테이블의 정의. 개발 DB의 SQL만 봤다.
- 배운 것:
  - 컬럼 두 개의 조합에 거는 유일 제약은 필드에 붙이는 `@Column(unique = true)`로 표현할 수 없어 `@Table`의 `uniqueConstraints`에 적는다. `columnNames`에는 Java 필드 이름이 아니라 DB 컬럼 이름을 쓴다.
  - `@JoinColumn(name = ...)`은 바로 아래 필드가 DB의 어느 컬럼에 저장되는지 적는 자리다.
  - 엔티티의 내용 대부분은 PLAN 5.2의 표를 Java 문법으로 옮긴 것이다. 새로 본 애너테이션은 `@UniqueConstraint` 하나였고 나머지는 `User`와 `ExpenditureRequest`에서 쓴 것이다.
- 문제가 있었다면:
  - 뼈대의 빈칸을 채우다 값이 한 칸씩 밀려 들어갔다(`@JoinColumn`의 이름 자리에 `User`와 `500`). 실행하기 전 리뷰에서 고쳤다.
- 알아 둘 것:
  - `decision`과 `step`에 값 목록을 제한하는 CHECK가 자동으로 붙었다(`decision in ('APPROVED','REJECTED')`, `step in ('APPROVAL')`). PLAN 5.2에 없던 추가분이다. M9에서 `REVIEW` 단계를 넣으면 `step`의 CHECK도 바꿔야 한다. M8-2에서 "PLAN과 달라진 점"으로 정리한다.
  - `add constraint ... unique`보다 먼저 `alter table approval_decisions drop index uk_approval_decisions_request_step`이 실행됐다. 방금 만든 테이블인데도 나왔고, 서버는 정상적으로 시작됐다. 이유는 직접 확인하지 않았다.
  - 외래 키 제약 두 개의 이름은 Hibernate가 자동으로 붙였다.
  - "반려일 때는 의견 필수"는 넣지 않았다. M3-3에서 넣는다.
- 다음에 할 일: M1-3 구간 ③ — `approval` 패키지(main)에 `ApprovalDecisionRepository`를 만들고, 테스트 쪽에 결정을 저장하는 테스트와 같은 `(request_id, step)`을 두 번 저장하면 예외가 나는 테스트를 쓴다.


## 2026-12-23 · M1-3 구간 ③ ApprovalDecisionRepository와 저장·중복 테스트
- 한 일:
  - `approval` 패키지(main)에 `ApprovalDecisionRepository`를 만들었다. `JpaRepository<ApprovalDecision, Long>`을 상속하고 직접 만든 메서드는 없다.
  - 테스트 쪽에 `approval` 패키지를 만들고 `ApprovalDecisionRepositoryTest`를 썼다. 테스트는 두 개다.
    - `save_thenFindById_returnsDecision`: 결정을 저장하고 `flush`, `clear`를 한 뒤 다시 읽으면 요청 id, 단계, 결정자 id, 결정 결과가 저장한 값과 같다. 의견은 비어 있고 `decidedAt`은 채워져 있다.
    - `save_sameRequestAndStepTwice_fails`: 같은 요청의 같은 단계에 두 번째 결정을 `saveAndFlush`하면 `DataIntegrityViolationException`이 난다. 두 번째 결정은 다른 승인자가 반려로 내리게 했다.
  - 코드는 두 번에 나눠 커밋했다(저장소와 저장 테스트, 중복 테스트).
- 확인한 것:
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL. 테스트 보고서에서 10 tests, 0 failures를 확인했다(`ApprovalDecisionRepositoryTest` 2, `ExpenditureRequestRepositoryTest` 3, `UserRepositoryTest` 3, `HealthControllerTest` 1, `SecureFinancialApprovalApplicationTests` 1).
  - 구간 ②에서 `alter table` 문장으로만 본 `(request_id, step)` 유일 제약이 실제로 두 번째 저장을 거부한다. 결정자와 결정 결과가 달라도 거부한다.
  - `decision`, `step`이 DB에 저장됐다가 다시 읽혀도 같은 enum 값이다. `decidedAt`이 자동으로 채워진다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 예외가 어떤 제약 때문에 났는지. 예외의 종류만 봤고 제약 이름(`uk_approval_decisions_request_step`)은 확인하지 않았다.
  - 다른 요청이면 같은 단계의 결정이 저장되는지(제약이 너무 넓게 걸리지 않았는지).
  - 두 저장이 동시에 들어오는 경우. 순서대로 두 번 저장했다. 동시는 M7에서 한다.
  - 테스트 DB에 만들어진 테이블의 정의.
- 배운 것:
  - 결정 한 건을 저장하려면 사용자 두 명, 요청, 결정 순서로 저장해야 한다. 결정이 요청과 결정자를 외래 키로 가리키기 때문이다.
  - 유일 제약은 `(request_id, step)`만 본다. 누가 무엇을 결정했는지는 보지 않는다.
  - `save`는 SQL을 언제 보낼지 JPA에 맡기고, `saveAndFlush`는 지금 바로 보낸다. DB가 거부하는지를 그 자리에서 보려면 `saveAndFlush`를 쓴다.
  - Gradle은 지난 실행 이후 코드가 바뀌지 않았으면 테스트를 다시 돌리지 않고 `up-to-date`로 끝낸다. 실제로 돌아간 시각은 테스트 보고서 맨 아래에 있다.
- 문제가 있었다면:
  - 처음 실행한 `./gradlew test`에서 9개 중 8개가 실패했다. DB를 쓰지 않는 `HealthControllerTest`만 통과했다 → 함께 실행한 `docker compose ps`가 `failed to connect to the docker API ... check if ... the daemon is running`을 출력했다. Docker Desktop이 꺼져 있었다 → Docker Desktop을 켰다. `docker compose ps`에서 `mysql`, `mysql-test` 모두 `Up 3 seconds`였다 → 다시 실행해 9개가 모두 통과했다.
  - 12월 19일(M1-2 구간 ③)의 실패도 증상이 같았다(`HibernateException at DialectFactoryImpl`, DB를 쓰는 테스트만 실패). 그날은 Docker의 상태를 보지 못했으므로 같은 원인이라고 확인한 것은 아니다.
- 알아 둘 것:
  - 정정: M1-2 구간 ③에 "`mysql-test` 컨테이너는 볼륨이 없어 띄울 때마다 DB를 새로 준비한다"고 적었는데 정확하지 않다. 오늘 `mysql-test`는 `Created 12 days ago`인 채로 다시 켜졌고, 켜진 지 몇 초 만에 테스트가 통과했다. 컨테이너를 멈췄다가 다시 켜는 것은 안의 데이터를 그대로 둔다. DB를 새로 준비하는 것은 컨테이너를 지우고 새로 만들 때다(`docker compose down` 뒤 `up`).
  - 테스트를 돌리기 전에 Docker Desktop이 켜져 있는지 본다. M8-1에서 README의 테스트 방법에 이 전제를 적는다.
  - 테스트 안에서는 DRAFT 상태인 요청에 결정을 붙였다. 테이블 저장만 확인하는 테스트라 그렇고, 실제로는 M3에서 상태 전이 규칙으로 막는다.
  - M7-3에서 이 예외를 409로 바꿀 때는 어떤 제약이 깨졌는지 구분한다. 로그인 ID 중복 같은 다른 유일 제약 위반까지 "이미 처리됨"으로 답하지 않기 위해서다.
- 다음에 할 일: M1-3의 완료 여부를 정한다. 완료라면 M1-4 — 감사 로그 엔티티(값을 바꾸는 메서드 없음)를 만들고, 저장소에는 저장과 조회만 둔다.


## 2026-12-23 · M1-4 구간 ① 감사 로그 enum
- 한 일:
  - M1-3을 완료로 정했다. 확인하지 않고 남긴 것(어떤 제약이 걸렸는지, 다른 요청이면 저장되는지, 동시 저장)은 M1-3 구간 ③의 기록에 있다.
  - `audit` 패키지를 만들었다. PLAN에 없던 이름이라 이번에 정했다.
  - `AuditAction` enum을 만들었다. 값은 PLAN 4.3의 `REQUEST_CREATED`, `REQUEST_UPDATED`, `REQUEST_SUBMITTED`, `REQUEST_CANCELED`, `REQUEST_APPROVED`, `REQUEST_REJECTED`.
  - `AuditTargetType` enum을 만들었다. 값은 `EXPENDITURE_REQUEST` 하나다.
  - `AuditResult` enum을 만들었다. 값은 PLAN 5.2의 `SUCCESS`, `DENIED`.
  - 감사 로그의 이전·이후 상태를 문자열(`String`)로 두기로 정했다. 대안은 `RequestStatus` enum을 그대로 쓰는 것이었다. 감사 로그가 요청의 상태 enum에 묶이지 않게 하려는 것이다. 구간 ②에서 적용한다.
- 확인한 것:
  - enum 세 개를 추가한 뒤 전체 `./gradlew test`가 BUILD SUCCESSFUL.
  - `git status`에 새 폴더 `src/main/java/io/github/drugjangsu/sfas/audit/` 하나만 보였다. `ls`로 세 파일을 확인했다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 세 enum이 테이블 컬럼으로 저장되는 것. 아직 어디서도 쓰지 않는다. 구간 ②와 ③에서 한다.
  - 이번 실행의 테스트 보고서. 테스트를 추가하지 않아 열어 보지 않았다.
- 배운 것:
  - 전이는 일곱 개(T1~T7)지만 행위 종류는 여섯 개다. 취소 두 가지(T4, T5)가 `REQUEST_CANCELED`를 함께 쓴다.
  - 반려(`REJECTED`)와 거부(`DENIED`)는 다른 일이다. 반려는 승인자가 검토하고 내린 결정이라 성공한 행위이고, 거부는 권한이 없는 시도가 서버에 막힌 것이다. 감사 로그에서는 `action`과 `result`로 나뉘어 적힌다.
  - 이 프로젝트에서 승인은 approve로 쓴다. authorize는 권한 검사(인가)를 뜻하는 말이다.
  - 코드의 이름은 어느 철자가 옳으냐보다 한 가지로 통일돼 있느냐가 중요하다. 이 프로젝트는 `CANCELED`(L 하나)로 쓴다.
- 문제가 있었다면:
  - `AuditAction`의 세 값을 처음에 `REQUEST_CANCELLED`, `REQUEST_AUTHORIZED`, `REQUEST_DENIED`로 적었다. 컴파일은 되지만 PLAN 4.3, `RequestStatus`와 이름이 달라 리뷰에서 고쳤다.
- 알아 둘 것:
  - `DENIED` 값을 만들어 두었을 뿐이다. 거부된 시도를 실제로 기록할지는 D9에서 정한다(M6 시작 전).
  - 로그인 관련 행위 종류는 넣지 않았다. PLAN 5.2는 나중에 추가한다고 적고 있다.
  - 엔티티에서 이 enum들을 필드로 쓸 때 `@Enumerated(EnumType.STRING)`과 `@JdbcTypeCode(SqlTypes.VARCHAR)`를 함께 붙인다. 이유는 M1-1 구간 ②의 트러블슈팅에 있다.
- 다음에 할 일: M1-4 구간 ② — `audit` 패키지(main)에 `AuditLog` 엔티티를 만든다. 다른 테이블과 연관관계를 걸지 않고, 값을 바꾸는 메서드를 두지 않는다.


## 2026-12-23 · M1-4 구간 ② AuditLog 엔티티
- 한 일:
  - `audit` 패키지에 `AuditLog` 엔티티를 만들었다. 테이블은 `audit_logs`, 필드는 `id`, `occurredAt`, `actorId`, `actorUsername`, `action`, `targetType`, `targetId`, `beforeStatus`, `afterStatus`, `result`, `detail`.
  - 다른 테이블과 연관관계를 걸지 않았다. 행위자와 대상을 id 숫자와 글자로 저장한다(PLAN 5.2).
  - 이전·이후 상태는 구간 ①에서 정한 대로 문자열(`String`)로 두었다.
  - 생성자는 `id`와 `occurredAt`을 받지 않는다. `id`는 DB가, 시각은 `@CreationTimestamp`가 정한다(R11).
  - 모든 컬럼에 `updatable = false`를 붙이고 setter를 만들지 않았다. getter 11개는 IntelliJ의 생성 기능으로 만들었다.
- 확인한 것:
  - `./gradlew bootRun`에서 실행된 `create table audit_logs`의 컬럼 11개가 PLAN 5.2와 일치한다: `id bigint not null auto_increment`, `occurred_at datetime(6) not null`, `actor_id bigint`, `actor_username varchar(30)`, `action varchar(40) not null`, `target_type varchar(30) not null`, `target_id bigint`, `before_status varchar(20)`, `after_status varchar(20)`, `result varchar(10) not null`, `detail varchar(500)`.
  - `create table` 뒤에 `alter table audit_logs` 문장이 없었다. 외래 키와 유일 제약이 걸리지 않았다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL.
  - `git status`에 새 파일 `src/main/java/io/github/drugjangsu/sfas/audit/AuditLog.java` 하나만 보였다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 로그를 실제로 저장하고 다시 읽는 것, `occurredAt`이 자동으로 채워지는 것. 구간 ③의 테스트에서 한다.
  - `actorId`가 비어 있는 로그가 저장되는지.
  - 테스트 DB에 만들어진 테이블의 정의. 개발 DB의 SQL만 봤다.
- 배운 것:
  - 감사 로그는 그 시점에 일어난 사실을 적는 독립 기록이다. 사용자나 요청이 나중에 어떻게 되든 영향받지 않도록 관계가 아니라 값으로 남긴다. 그래서 `@ManyToOne`이 없다.
  - 비어 있을 수 있는 숫자는 `Long`으로 쓴다. 로그인하지 않은 시도는 행위자 id가 없다.
  - IntelliJ의 생성자 만들기는 필드를 전부 인자로 넣는다. 밖에서 받으면 안 되는 필드(`id`, 시각)는 직접 빼야 한다.
  - 시각을 생성자로 받으면 호출하는 코드가 원하는 시각을 적을 수 있게 된다. 감사 기록의 시각은 서버가 정해야 한다.
- 문제가 있었다면:
  - `result`의 타입을 비워 둔 채 IntelliJ로 생성자와 getter를 만들었다. 그 결과 생성자가 `id`와 `occurredAt`을 받고 `result`는 받지 않았으며, `actorUsername` 필드와 getter 두 개가 빠졌다. 컴파일은 되는 상태였다 → 실행하기 전 리뷰에서 발견했다. 그대로였다면 `result`가 항상 비어 저장할 때마다 NOT NULL 제약으로 실패했을 것이다 → 타입을 `AuditResult`로 채우고, 빠진 필드를 넣고, 생성자를 고치고, getter 두 개를 추가했다 → `create table`의 컬럼 11개와 전체 테스트 통과로 확인했다. 저장이 실제로 되는지는 구간 ③에서 확인한다.
- 알아 둘 것:
  - `action`, `result`, `target_type`에 값 목록을 제한하는 CHECK가 자동으로 붙었다. PLAN 5.2에 없던 추가분이다. 나중에 로그인 관련 행위 종류를 `AuditAction`에 넣으면 `action`의 CHECK도 바꿔야 한다. M8-2에서 "PLAN과 달라진 점"으로 정리한다.
  - 인덱스는 걸지 않았다. PLAN 5.3대로 M6에서 조회 API를 만들 때 실제 쿼리를 보고 정한다.
  - 수정·삭제를 막는 것은 지금 "수단을 만들지 않는 것"뿐이다. DB에 직접 접속한 변경은 막지 못한다(PLAN 7.7의 한계).
- 다음에 할 일: M1-4 구간 ③ — `audit` 패키지(main)에 `AuditLogRepository`를 만든다. 저장과 조회만 열어 두는 방법을 먼저 정한 뒤, 테스트 쪽에 저장·조회 테스트를 쓴다.


## 2026-12-24 · M1-4 구간 ③ AuditLogRepository와 저장·조회 테스트
- 한 일:
  - `audit` 패키지(main)에 `AuditLogRepository`를 만들었다. `JpaRepository`가 아니라 메서드가 없는 `Repository<AuditLog, Long>`을 상속하고, `save`와 `findById` 두 메서드만 직접 적었다. 대안은 다른 저장소들처럼 `JpaRepository`를 상속하는 것이었다. 그러면 `delete`, `deleteAll` 같은 삭제 메서드가 함께 따라온다.
  - 테스트 쪽에 `audit` 패키지를 만들고 `AuditLogRepositoryTest`를 썼다. `save_thenFindById_returnsLog`는 로그를 저장하고 `flush`, `clear`를 한 뒤 다시 읽어, 행위자 id, 로그인 ID, 행위 종류, 대상 종류, 대상 id, 이전 상태, 이후 상태, 결과가 저장한 값과 같은지 본다. `detail`은 비어 있고 `occurredAt`은 채워져 있다.
  - 코드를 복사하지 않고 직접 타이핑했다.
- 확인한 것:
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL. 테스트 보고서에서 11 tests, 0 failures를 확인했다(`AuditLogRepositoryTest` 1, `ApprovalDecisionRepositoryTest` 2, `ExpenditureRequestRepositoryTest` 3, `UserRepositoryTest` 3, `HealthControllerTest` 1, `SecureFinancialApprovalApplicationTests` 1).
  - 사용자와 요청을 미리 저장하지 않고도 감사 로그가 저장된다. 행위자 id와 대상 id에 아무 숫자를 넣었다. 외래 키가 없기 때문이다.
  - enum 세 개(`action`, `targetType`, `result`)가 DB에 저장됐다가 다시 읽혀도 같은 값이다. `occurredAt`이 자동으로 채워진다.
  - 커밋 전에 `grep`으로 `getAction` 검사가 한 줄, `getBeforeStatus` 검사가 한 줄인 것을 확인했다. 그 뒤의 `./gradlew test`는 `4 up-to-date`였다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 행위자 id가 비어 있는(`null`) 로그가 저장되는지.
  - `DENIED` 결과의 로그.
  - 삭제 메서드가 없다는 것을 자동화 테스트로 확인하지는 않았다. 인터페이스에 적지 않았다는 것이 근거다.
  - 테스트 DB에 만들어진 테이블의 정의.
- 배운 것:
  - `Repository`는 메서드가 하나도 없는 인터페이스이고, `CrudRepository`를 거쳐 `JpaRepository`로 내려가며 메서드가 늘어난다. Spring Data는 인터페이스에 적힌 메서드만 구현해 준다. 필요한 것만 적으면 나머지는 호출 자체가 컴파일되지 않는다.
  - `assertThat(...)`으로 끝나는 줄은 검사가 아니다. 뒤에 `.isPresent()` 같은 메서드가 붙어야 검사다. `assertThat((found).isPresent())`는 컴파일되고 통과하지만 아무것도 확인하지 않는다.
  - `AssertionFailedError`는 검사한 값이 기대와 달랐다는 뜻이고, `파일이름:줄번호`가 틀린 줄을 알려 준다. DB 연결 실패 때의 `IllegalStateException`과 달리 그 테스트 하나만 실패한다.
  - 테스트 보고서는 `./gradlew test`를 실행할 때마다 새로 만들어진다. 맨 아래 시각으로 언제 것인지 구분한다.
  - 이 저장소에는 `saveAndFlush`가 없다. 적지 않았기 때문이다. SQL을 바로 보낼 때는 `em.flush()`를 쓴다.
- 문제가 있었다면:
  - 테스트의 기대값을 `AuditAction.REQUEST_SUBMITTED`로 잘못 적었다 → `./gradlew test`에서 11개 중 이 테스트 하나가 `AssertionFailedError at AuditLogRepositoryTest.java:35`로 실패했다 → 35번째 줄의 기대값을 저장한 값과 같은 `REQUEST_APPROVED`로 고쳤다 → 다시 실행해 11개가 모두 통과했다.
  - 테스트가 잡아 주지 않는 실수가 두 번 있었다. 괄호를 잘못 써서 검사가 없는 줄이 됐고(`assertThat((found).isPresent())`), 위의 줄을 고치다가 이전 상태 검사를 행위 종류 검사로 덮어써 같은 검사가 두 번 들어갔다. 둘 다 테스트는 통과하는 상태였고 리뷰에서 발견했다 → 각각 `assertThat(found).isPresent()`, `getBeforeStatus()` 검사로 고쳤다 → `grep`으로 줄을 확인했다.
- 알아 둘 것:
  - 테스트가 통과한다는 것은 "적어 둔 검사가 모두 맞았다"는 뜻이다. 검사를 빠뜨렸는지는 알려 주지 않는다. 커밋 전에 확인 부분을 한 줄씩 읽는다.
  - `save`는 id가 이미 있는 객체를 받으면 수정으로 동작한다. `AuditLog`는 setter가 없고, 생성자가 id를 받지 않고, 모든 컬럼이 `updatable = false`라 이 경로로 값을 바꿀 수단이 없다. 다만 "수정이 실제로 안 된다"를 테스트로 확인한 것은 아니다.
  - 조회 메서드는 `findById` 하나다. 감사 로그 목록과 조건 조회는 M6-4에서 필요할 때 추가한다.
- 다음에 할 일: M1-4의 완료 여부를 정한다. 완료라면 M1-5 — 로컬·테스트용 시드 계정(요청자 2명, 승인자 1명, 요청자 겸 승인자 1명, 감사자 1명)을 넣는다. 비밀번호는 M4에서 채운다.


## 2026-12-24 · M1-5 구간 ①② SeedAccountLoader와 테스트
- 한 일:
  - M1-4를 완료로 정했다. 확인하지 않고 남긴 것(행위자 id가 비어 있는 로그, `DENIED` 로그, 수정이 실제로 안 되는지)은 M1-4 구간 ③의 기록에 있다.
  - 시드 계정을 넣는 방식을 정했다. Java 코드로 넣는다. 대안은 SQL 파일(`data.sql`)이었다. 이미 만든 엔티티와 저장소를 쓸 수 있고, 이미 있는 계정을 건너뛰기 쉽기 때문이다.
  - 자동 실행은 local에서만 하기로 정했다. PLAN 8.3은 "로컬·테스트용"이라고 적고 있지만, 테스트들이 `requester1`, `approver1` 같은 로그인 ID를 직접 만들어 쓰고 있어 시드가 먼저 들어가 있으면 유일 제약에 걸릴 수 있다. 테스트에서는 필요한 테스트가 같은 코드를 직접 부른다.
  - 비밀번호 칸에는 표시용 값 `NOT_SET_UNTIL_M4`를 넣기로 정했다. `password_hash`가 NOT NULL이라 비워 둘 수 없고, 실제 해시는 M4에서 채운다.
  - `user` 패키지(main)에 `SeedAccountLoader`를 만들었다. `load()`는 계정 다섯 개를 넣는다: `requester1`·`requester2`(REQUESTER), `approver1`(APPROVER), `dual1`(REQUESTER, APPROVER), `auditor1`(AUDITOR). 이미 있는 로그인 ID는 건너뛴다.
  - 테스트 쪽에 `SeedAccountLoaderTest`를 썼다. 테스트는 두 개다.
    - `load_createsFiveAccountWithRoles`: 한 번 부르면 사용자가 다섯 명이고, `requester1`, `approver1`, `dual1`, `auditor1`의 역할이 계획과 같다.
    - `load_twice_keepsFiveAccounts`: 두 번 불러도 사용자가 다섯 명이다.
- 확인한 것:
  - 고친 뒤 전체 `./gradlew test`가 BUILD SUCCESSFUL. 직전의 실패한 실행에서 테스트가 모두 13개 실행된 것을 봤다.
  - `auditor1`은 `containsExactly(Role.AUDITOR)`로 확인했다. 감사자가 다른 역할을 함께 갖지 않는다(PLAN 3.4의 제안을 시드 구성으로 지킨다).
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다. 표시용 값 `NOT_SET_UNTIL_M4`는 걸리지 않았다.
- 확인하지 않은 것:
  - local에서 서버를 켰을 때 계정이 실제로 들어가는지. 아직 `load()`를 부르는 곳이 없다. 구간 ③에서 한다.
  - `requester2`의 역할. 테스트에서 따로 확인하지 않았다.
  - 저장된 비밀번호 칸의 값. `User`에 그 값을 읽는 메서드가 없다.
  - 이번 통과한 실행의 테스트 보고서는 열어 보지 않았다.
- 배운 것:
  - `@Component`는 Spring이 그 클래스를 하나 만들어 관리하게 하는 표시다.
  - 실제 코드에서는 필요한 부품을 생성자로 받는다. Spring이 만들 때 넣어 주고, 테스트에서는 `new SeedAccountLoader(userRepository)`처럼 직접 넣어 줄 수 있다.
  - `@DataJpaTest`는 엔티티와 저장소만 준비한다. `@Component`가 붙은 다른 클래스는 만들어 주지 않는다.
  - `Role... roles`의 점 세 개는 값을 몇 개든 받는다는 뜻이다.
  - `orElseThrow()`는 값이 있으면 꺼내고 없으면 예외를 던진다. `containsExactly`는 적은 것이 빠짐없이, 그것만 들어 있는지 본다.
  - 테스트가 실패하면 코드가 틀렸는지, 테스트에 적은 기대가 틀렸는지를 둘 다 본다. 기준은 계획(계정 표)이다.
- 문제가 있었다면:
  - 역할을 확인하는 줄의 로그인 ID를 `approver1` 대신 `requester2`로 잘못 적었다 → `./gradlew test`에서 13개 중 이 테스트 하나가 `AssertionFailedError at SeedAccountLoaderTest.java:31`로 실패했다 → 31번째 줄이 "`requester2`의 역할은 APPROVER"라고 말하고 있었고, `SeedAccountLoader`는 계획대로 REQUESTER를 주고 있었다. 틀린 쪽은 테스트였다 → 로그인 ID를 `approver1`로 고쳤다 → 다시 실행해 BUILD SUCCESSFUL.
- 알아 둘 것:
  - 표시용 값 `NOT_SET_UNTIL_M4`는 해시 형식이 아니다. M4에서 비밀번호 검사를 붙이면 어떤 비밀번호와도 일치하지 않을 것으로 예상한다. 실제로 그런지는 M4에서 확인한다.
  - 같은 모양이 반복되는 긴 줄은 복사한 뒤 고치고, 커밋 전에 확인 줄을 한 줄씩 읽는다.
  - 시드 계정의 로그인 ID와 표시 이름은 모두 가상이다. M8-1에서 README에 적는다.
- 다음에 할 일: M1-5 구간 ③ — local 프로필에서만 서버가 시작할 때 `SeedAccountLoader.load()`를 부르는 부품을 만든다. 서버를 켠 뒤 개발 DB에 계정 다섯 개가 들어갔는지, 다시 켜도 다섯 개인지 확인한다.


## 2026-12-24 · M1-5 구간 ③ LocalSeedRunner와 개발 DB 확인
- 한 일:
  - `user` 패키지(main)에 `LocalSeedRunner`를 만들었다. `@Profile("local")`이 붙어 있고 `ApplicationRunner`를 구현한다. 서버가 다 뜬 직후 `SeedAccountLoader.load()`를 한 번 부른다.
  - 서버를 두 번 켜서 개발 DB에 계정이 들어가는 것과 다시 켜도 늘지 않는 것을 확인했다.
- 확인한 것:
  - 시작 전 개발 DB의 `users`는 비어 있었다.
  - 첫 번째 `./gradlew bootRun`: `Started SecureFinancialApprovalApplication` 줄 뒤에 계정마다 `select`(있는지 확인) → `insert into users` → `insert into user_roles` 순서로 SQL이 나왔다. `insert into users` 5번, `insert into user_roles` 6번(`dual1`만 두 번).
  - 조회 결과 사용자 5명(`requester1`, `requester2`, `approver1`, `dual1`, `auditor1`), 역할 6줄. `password_hash`는 모두 `NOT_SET_UNTIL_M4`.
  - 두 번째 `./gradlew bootRun`: `Started` 뒤에 `select`만 나오고 `insert`는 없었다. `select count(*) from users`는 5.
  - `LocalSeedRunner`를 추가한 뒤 전체 `./gradlew test`가 BUILD SUCCESSFUL. 새 테스트는 추가하지 않았다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - test 프로필에서 `LocalSeedRunner`가 만들어지지 않는다는 것을 직접 확인하지는 않았다. `@Profile("local")`과 테스트가 그대로 통과한 것이 근거다.
  - `LocalSeedRunner`의 자동화 테스트는 없다. 서버를 켜서 눈으로 확인했다.
- 배운 것:
  - 프로필은 실행 환경의 이름이다. `@Profile("local")`이 붙은 클래스는 local일 때만 만들어진다.
  - `ApplicationRunner`는 서버가 다 뜬 직후에 한 번 실행할 일을 적는 약속이다. `implements`로 그 약속을 지키겠다고 선언하고 `run` 메서드를 채운다.
  - "무엇을 하는가"(`SeedAccountLoader`)와 "언제 하는가"(`LocalSeedRunner`)를 다른 클래스로 나누면, 앞의 것은 프로필과 상관없이 테스트할 수 있다.
  - `docker compose exec mysql sh -c '...'`로 DB 컨테이너 안에서 조회할 수 있다. 계정과 비밀번호는 컨테이너가 가진 환경 변수(`$MYSQL_USER` 등)를 쓰므로 직접 치지 않는다.
  - `hex(컬럼)`은 저장된 값을 글자로 바꾸지 않고 16진수로 보여 준다. 화면 표시가 믿기 어려울 때 쓴다.
  - 서버가 켜져 있는 터미널에는 다른 명령을 칠 수 없다. 서버를 끄고 치거나 새 터미널 탭을 연다. DB 컨테이너는 서버와 별개라 서버를 꺼도 조회된다.
- 문제가 있었다면:
  - 조회 결과에서 표시 이름이 `요청자1`이 아니라 `???1`로 보였다 → 저장이 깨진 것인지 화면 표시만 깨진 것인지 구분해야 했다 → `--default-character-set=utf8mb4` 옵션을 붙이고 `hex(display_name)`을 함께 조회했다 → `requester1`의 값이 `EC9A94ECB2ADEC9E9031`이었고 한글도 `요청자1`로 보였다. 저장은 정상이고, 컨테이너 안 조회 프로그램의 기본 글자 설정이 한글을 표시하지 못한 것이었다.
  - `LocalSeedRunner`에서 `seedAccountLoader.loader.load()`라고 적어 컴파일되지 않았다. 리뷰에서 `seedAccountLoader.load()`로 고쳤다.
- 알아 둘 것:
  - 한글이 들어 있는 표를 컨테이너 안에서 조회할 때는 `--default-character-set=utf8mb4`를 붙인다.
  - 두 번째 실행에서 `select`가 다섯 번이 아니라 열 번 나왔다. `users` 조회마다 `user_roles` 조회가 한 번씩 따라붙었다. `User`의 역할이 `FetchType.EAGER`라서 사용자를 읽을 때 역할도 바로 읽는다. 서버를 켤 때 한 번만 일어나는 일이라 그대로 둔다.
  - 개발 DB는 서버를 꺼도 데이터가 남는다(`mysql-data` 볼륨). 시드 계정은 한 번 들어가면 계속 있다.
  - M4에서 시드 계정의 비밀번호 칸을 실제 해시로 바꿀 때, 이미 들어가 있는 계정은 `createIfAbsent`가 건너뛴다. 그때 기존 계정을 어떻게 갱신할지 정해야 한다.
  - M8-1에서 README에 시드 계정 목록을 적는다.
- 다음에 할 일: M1-5와 M1 전체의 완료 여부를 정한다. 완료라면 M2를 시작하기 전에 D10(요청 목록 API 구성)을 정한다.


## 2026-12-24 · M1 완료
- 한 일:
  - M1-5와 M1 전체를 완료로 정했다.
  - PLAN.md를 v0.6으로 고쳤다. 머리말의 구현 상태와 "현재 위치"를 M1 완료로 바꾸고, M9의 묶음 순서를 보완했다.
- 확인한 것 (PLAN 8.3의 완료 기준과 대조):
  - 5.2의 테이블 다섯 개가 모두 엔티티로 있고, 저장소 네 개의 저장·조회 테스트가 통과한다.
  - 계획한 테스트 세 종류가 모두 있다: 엔티티별 저장·조회, 유일 제약 위반(`save_sameRequestAndStepTwice_fails`), 로그인 ID 중복(`save_duplicateUsername_fails`).
  - 다섯 테이블의 `create table` 문장을 5.2와 대조한 기록이 각 구간에 있다.
  - 테스트는 13개이고 마지막 전체 실행이 BUILD SUCCESSFUL이다.
- 확인하지 않은 것:
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다. 지금까지의 테스트는 저장되는지와 DB 제약이 걸리는지까지다.
  - 구간마다 "확인하지 않은 것"으로 남긴 항목들. 각 구간의 기록에 있다.
- 계획과 달라진 것 (M8-2에서 정리한다):
  - `version` 컬럼은 M7로 미뤘다.
  - enum 컬럼에 값 목록을 제한하는 CHECK가 자동으로 붙었다.
  - 시드 계정의 자동 실행은 local에서만 한다.
  - 감사 로그의 이전·이후 상태는 문자열로 저장한다.
  - 감사 로그 저장소는 `JpaRepository`가 아니라 `Repository`를 상속한다.
- 다음에 할 일: M2를 시작하기 전에 D10(요청 목록 API 구성)을 정한다. 그 뒤 M2-1 — "현재 행위자" 부품(임시로 `X-Actor-Id` 헤더)과 요청 생성 API.



## 2026-12-24 · D10 결정, M2-1 구간 ①② 생성용 DTO와 서비스
- 한 일:
  - D10(요청 목록 API 구성)을 "역할별로 분리"로 정하고 PLAN.md를 v0.7로 고쳤다. 내 요청 `GET /api/requests/mine`, 결재 대상 `GET /api/approvals`, 감사용 전체 `GET /api/audit/requests`로 나눈다. 단건 조회는 `GET /api/requests/{id}` 하나다.
  - 구간 ①: `expenditure` 패키지(main)에 레코드 두 개를 만들었다. `ExpenditureCreateRequest`(입력: 제목, 집행 구분, 금액, 사유)와 `ExpenditureResponse`(응답: 열 칸, 엔티티를 응답으로 바꾸는 `from`).
  - 구간 ②: `ExpenditureRequestService`를 만들었다. `create(Long actorId, ExpenditureCreateRequest body)`가 행위자를 찾고, 요청을 만들어 저장하고, 응답으로 바꿔 돌려준다. `@Service`와 `@Transactional`을 붙였다.
  - 행위자 id에 해당하는 사용자가 없으면 `IllegalArgumentException`을 던지기로 했다. 전용 예외 클래스는 만들지 않았다. 이 경우는 임시 헤더를 쓰는 M2~M3에만 생기기 때문이다.
  - `ExpenditureRequestServiceTest`에 테스트 두 개를 썼다.
- 확인한 것:
  - `create_savesDraftOwnedByActor`: 응답에 id가 있고, 작성자 id가 넘긴 행위자의 id이고, 상태가 `DRAFT`이고, 제목·집행 구분·금액·사유가 입력한 값과 같다. 요청이 한 건 저장됐다.
  - `create_unknownActor_fails`: DB에 없는 id(999999)로 부르면 `IllegalArgumentException`이 나고, 요청은 0건이다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL이고 보고서가 15 tests, 0 failures다(기존 13개 + 2개).
  - 커밋 전에 확인 줄 열 개를 `grep`으로 뽑아 한 줄씩 대조했다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 금액이 빠진 입력. `amount`가 `null`이면 `Long`을 `long`으로 바꾸는 줄에서 `NullPointerException`이 날 것으로 예상한다. 실행해 보지는 않았다. M2-4(입력 검증)에서 막는다.
  - `@Transactional`이 실제로 롤백하는지. 없는 행위자의 경우는 저장하기 전에 예외가 나므로, 0건이라는 결과가 롤백의 증거는 아니다.
  - Spring이 만들어 준 서비스로 부르는 경우. 테스트에서는 `new`로 직접 만들었다.
  - JSON과 DTO 사이의 변환, HTTP 호출. 컨트롤러가 아직 없다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - DTO는 API가 주고받는 데이터의 모양이다. 엔티티를 그대로 내보내지 않고 따로 둔다. 입력용 DTO에 상태와 작성자 칸이 없으므로 클라이언트는 그 값을 보낼 방법이 없다(R11).
  - `record`는 값만 담는 클래스를 짧게 쓰는 문법이다. 값을 꺼낼 때 `get`을 붙이지 않는다(`body.title()`).
  - 입력용 DTO의 금액을 `Long`으로 두면 값이 빠졌을 때 0이 아니라 `null`이 된다. "빠졌다"와 "0원"을 구분할 수 있다.
  - 서비스는 업무 규칙이 사는 곳이다. 행위자 id를 스스로 알아내지 않고 인자로 받는다. M4에서 id의 출처가 헤더에서 로그인 정보로 바뀌어도 서비스는 그대로다.
  - `@Service`는 `@Component`와 같은 일을 하고 이름으로 역할을 밝힌다. `@Transactional`은 메서드 안의 DB 작업을 하나로 묶는다.
  - `orElseThrow(() -> new 예외(...))`는 값이 있으면 꺼내고 없으면 괄호 안의 예외를 던진다.
  - `@DataJpaTest`가 없으면 Spring이 뜨지 않아 `@Autowired` 자리가 채워지지 않는다. 컴파일은 통과하므로 빨간 줄로는 보이지 않는다.
- 문제가 있었다면:
  - 사유를 확인하는 줄의 기대값을 "업무용 노트북 교체" 대신 "업무용 노트북 구매"로 적었다 → `./gradlew test`에서 15개 중 하나가 `AssertionFailedError at ExpenditureRequestServiceTest.java:39`로 실패했다 → 준비 단계에서 넣은 값은 "교체"였고 서비스는 그대로 돌려줬다. 틀린 쪽은 테스트의 기대값이었다 → "교체"로 고쳤다 → 다시 실행해 BUILD SUCCESSFUL.
  - 테스트를 처음 썼을 때 `@DataJpaTest`와 그 import가 빠져 있었고, 없는 변수 `actorId`를 썼고, 메서드 이름 한 곳이 비어 있었다. 실행 전 리뷰에서 고쳤다.
- 알아 둘 것:
  - 입력과 기대값에 같은 글자를 두 번 치면 어긋나기 쉽다. 제목 "노트북 구매"와 사유 "업무용 노트북 교체"가 섞였다.
  - `ExpenditureCreateRequest`의 `Request`는 "HTTP 요청으로 들어온 데이터"라는 뜻이고, `ExpenditureRequest`의 `Request`는 "집행 요청"이라는 업무 용어다. 앞의 것은 DTO, 뒤의 것은 엔티티다.
  - PLAN.md 0장 기록 표의 D10 "선택 이유" 칸은 아직 비어 있다. 직접 쓴다.
- 다음에 할 일: M2-1 구간 ③ — "현재 행위자" 부품을 만든다. `X-Actor-Id` 헤더에서 행위자 id를 읽는 일을 한 클래스에만 둔다. 컨트롤러는 이 부품에게만 묻는다.



## 2026-12-26 · M2-1 구간 ③ "현재 행위자" 부품
- 한 일:
  - `actor` 패키지(main)를 만들고 인터페이스 `CurrentActorProvider`를 두었다. 메서드는 `Long currentActorId()` 하나다.
  - 구현 `HeaderCurrentActorProvider`를 만들었다. 요청 헤더 `X-Actor-Id`를 읽어 숫자로 바꿔 돌려준다. `@Component`와 `@Profile({"local", "test"})`를 붙였다.
  - 헤더가 없으면 `IllegalArgumentException`을 던진다. 숫자가 아니면 `Long.parseLong`이 `NumberFormatException`을 던진다.
  - `HeaderCurrentActorProviderTest`에 테스트 세 개를 썼다.
- 확인한 것:
  - `currentActorId_readsHeader`: 헤더에 `"7"`이 있으면 `7L`을 돌려준다.
  - `currentActorId_missingHeader_fails`: 헤더가 없으면 `IllegalArgumentException`이 난다.
  - `currentActorId_notANumber_fails`: 헤더가 `"abc"`면 `NumberFormatException`이 난다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL이고 보고서가 18 tests, 0 failures다(기존 15개 + 3개).
  - 부품을 추가한 뒤에도 서버 전체를 띄우는 테스트(`contextLoads`)가 통과했다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - Spring이 넣어 주는 진짜 요청에서 헤더를 읽는 경우. 테스트에서는 가짜 요청(`MockHttpServletRequest`)을 직접 넣었다. 구간 ④에서 컨트롤러를 붙이면 확인된다.
  - local과 test가 아닌 프로필에서 이 부품이 만들어지지 않는다는 것. 그런 프로필이 아직 없다.
  - 헤더가 없거나 잘못됐을 때의 HTTP 응답. 지금은 500이 될 것으로 예상한다. M2-5에서 정한다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 프로필은 실행 환경에 붙이는 이름이다. 이 프로젝트에는 local(서버를 켤 때)과 test(테스트를 돌릴 때)가 있다. 설정 파일의 `on-profile`과 클래스의 `@Profile` 두 곳에서 쓴다.
  - 인터페이스는 메서드의 이름과 모양만 적은 약속이다. 컨트롤러가 약속의 이름만 알면, M4에서 구현을 바꿔도 컨트롤러는 그대로다.
  - `extends`는 물려받는 것이고 `implements`는 약속을 지키는 것이다. 클래스가 인터페이스를 따를 때는 `implements`, 인터페이스가 인터페이스를 넓힐 때는 `extends`를 쓴다(저장소가 `JpaRepository`를 `extends`한 것).
  - `@Override`는 Spring이 아니라 Java의 표시다. 실행에는 영향이 없고, 위에 그 이름의 메서드가 정말 있는지 컴파일할 때 검사한다.
  - `HttpServletRequest`는 들어온 HTTP 요청 하나를 나타낸다. 헤더는 요청에 함께 실려 오는 부가 정보이고 값은 항상 글자다.
  - `NumberFormatException`은 `IllegalArgumentException`의 한 종류다.
  - 필요한 것을 생성자로 받게 만들면 테스트에서 가짜를 넣을 수 있다. DB나 Spring이 필요 없는 테스트는 `@DataJpaTest` 없이 쓴다.
  - IntelliJ의 노란색은 오류가 아니라 제안이다. 빨간색이 컴파일 오류다.
- 문제가 있었다면:
  - 없다. 리뷰에서 오류 메시지의 띄어쓰기 한 칸을 고쳤다(`X-Actor-Id헤더가` → `X-Actor-Id 헤더가`). 처음 커밋하려 할 때 `grep`으로 반영되지 않은 것을 확인하고 고친 뒤 커밋했다.
- 알아 둘 것:
  - 헤더에 적힌 숫자를 그대로 믿는 방식이라, 누구든 남의 id를 적어 보낼 수 있다. M2~M3 동안의 임시 방식이고 M4에서 지운다(PLAN 6.5, M4-6).
  - M4에서는 `CurrentActorProvider`의 구현을 "로그인 정보에서 읽기"로 바꾸고 `HeaderCurrentActorProvider`를 삭제한다.
- 다음에 할 일: M2-1 구간 ④ — 컨트롤러 `POST /api/requests`를 만든다. "현재 행위자" 부품에게 id를 묻고 서비스의 `create`를 부른다. MockMvc 테스트를 쓰고 Postman으로 한 번 호출한다.



## 2026-12-26 · M2-1 구간 ④ 요청 생성 API와 Postman 호출
- 한 일:
  - `expenditure` 패키지(main)에 `ExpenditureRequestController`를 만들었다. `POST /api/requests`를 받아 "현재 행위자" 부품에게 id를 묻고 서비스의 `create`를 부른다. 성공하면 201을 돌려준다.
  - `ExpenditureRequestControllerTest`에 테스트 두 개를 썼다. `@SpringBootTest`, `@AutoConfigureMockMvc`, `@Transactional`을 붙였다.
  - Postman을 설치하고 켜진 서버에 요청을 한 번 보냈다.
- 확인한 것:
  - `create_returns201AndDraftOwnedByActor`: 201이 오고, 응답의 id가 숫자이고, 작성자 id가 헤더의 행위자이고, 상태가 `DRAFT`이고, 제목·집행 구분·금액·사유가 보낸 값과 같다. 요청이 한 건 저장됐다.
  - `create_ignoresStatusAndRequesterIdInBody`: 본문에 `"status": "APPROVED"`, `"requesterId": 999999`를 넣어 보내도 201이 오고, 상태는 `DRAFT`, 작성자는 헤더의 행위자다.
  - 위 두 테스트로, 진짜 요청 흐름에서 "현재 행위자" 부품이 `X-Actor-Id` 헤더를 읽는 것이 확인됐다(구간 ③에서 남긴 항목).
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL이고 보고서가 20 tests, 0 failures다(기존 18개 + 2개).
  - `./gradlew bootRun`: local 프로필, 포트 8080으로 떴다. 시드 계정은 이미 있어서 `select`만 나왔다. `requester1`의 id는 1이다.
  - Postman: `POST http://localhost:8080/api/requests`, 헤더 `X-Actor-Id: 1`, 본문 JSON 네 칸. 응답 `201 Created`, 본문의 `requesterId` 1, `status` `DRAFT`, `submittedAt` `null`.
  - 개발 DB 조회: `expenditure_requests`에 한 줄(`id` 1, `requester_id` 1, 금액 1500000, `DRAFT`).
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 헤더가 없거나 숫자가 아닐 때, 없는 행위자일 때의 HTTP 응답. 500이 될 것으로 예상한다. M2-5에서 정한다.
  - 금액이 빠지거나 0 이하일 때, 제목·사유가 빠졌을 때의 응답. M2-4에서 다룬다.
  - REQUESTER 역할이 없는 계정(예: `auditor1`)으로 요청을 만드는 경우. 지금은 역할을 검사하지 않으므로 만들어질 것이다. M5에서 막는다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 컨트롤러는 HTTP 요청을 받는 입구다. 업무 규칙은 적지 않고 받아서 서비스에 넘긴다.
  - `@RequestMapping`은 클래스의 공통 주소, `@PostMapping`은 POST 요청을 받는 메서드, `@RequestBody`는 본문 JSON을 DTO로 바꿔 받는다는 표시다. `@ResponseStatus`로 성공 응답 코드를 정한다.
  - 200은 "잘 처리됐다", 201은 "새로 만들어졌다"이다. 새로 만드는 POST에는 201을 쓴다.
  - 컨트롤러가 받는 타입은 약속(`CurrentActorProvider`)이다. 컨트롤러 파일에는 `X-Actor-Id`라는 글자가 없다.
  - `@SpringBootTest`는 서버 전체를 준비한다. 데이터를 스스로 되돌리지 않으므로 `@Transactional`을 직접 붙인다.
  - MockMvc는 서버를 띄우지 않고 요청을 흉내 낸다. `jsonPath("$.status")`는 응답 JSON의 `status` 칸을 가리킨다.
  - `"""`로 감싸면 여러 줄 글자를 그대로 적을 수 있다(텍스트 블록).
  - Postman은 요청을 보내는 쪽(클라이언트)이다. 서버와만 이야기하고 DB는 모른다. Postman, Spring Boot 서버(8080), MySQL 컨테이너(3308)는 따로 도는 프로그램이다.
  - 테스트는 자동으로 반복해서 지켜 주고, Postman은 진짜 서버의 응답을 한 번 눈으로 본다. 서로를 대신하지 않는다.
- 문제가 있었다면:
  - 첫 번째 테스트의 주소를 `/api/requests` 대신 `/api/reqeusts`로 적었다 → `./gradlew test`에서 20개 중 하나가 `AssertionError at ExpenditureRequestControllerTest.java:50`으로 실패했다 → 50번째 줄은 201을 확인하는 줄이고, 같은 서버에 맞는 주소로 보낸 두 번째 테스트는 통과했다. 틀린 쪽은 테스트가 보낸 주소였다 → 주소를 고쳤다 → 다시 실행해 BUILD SUCCESSFUL. 실패했을 때 실제로 온 응답 코드는 보고서에서 확인하지 않았다.
  - 컨트롤러의 응답 코드를 `HttpStatus.OK`로 적었다. 컴파일과 기존 테스트는 통과했다. 응답 코드를 확인하는 테스트가 아직 없었기 때문이다. 리뷰에서 PLAN 6장의 201과 다르다는 것을 보고 `CREATED`로 고쳤다.
- 알아 둘 것:
  - 개발 DB에 Postman으로 만든 요청 한 건(`id` 1)이 남아 있다. 가상 데이터다. M2-2에서 조회 대상으로 쓸 수 있다.
  - Postman은 구글 계정으로 로그인했다. 로그인하면 저장한 요청이 Postman 서버에 동기화된다. 실제 비밀번호나 토큰은 요청에 적어 두지 않는다.
  - Postman의 "프로젝트 폴더 연결"(Open Folder)은 하지 않았다. 저장소에 Postman 파일이 섞이지 않게 한다.
  - 컴파일과 테스트가 통과해도 계획과 다를 수 있다. 확인하는 테스트가 없는 값은 계획의 표와 직접 대조한다.
- 다음에 할 일: M2-2 — 단건 조회 `GET /api/requests/{id}`와 내 요청 목록 `GET /api/requests/mine`. 서비스에 조회 메서드를 더하는 것부터 한다.



## 2026-12-26 · M2-2 단건 조회와 내 요청 목록
- 한 일:
  - 구간 ①: 저장소에 `findByRequesterIdOrderByIdDesc`를 추가했다. 전용 예외 `RequestNotFoundException`(`RuntimeException`을 상속)을 만들었다. 서비스에 `get(actorId, requestId)`와 `listMine(actorId)`를 추가했다. 둘 다 `@Transactional(readOnly = true)`다.
  - 구간 ②: 컨트롤러에 `GET /api/requests/mine`과 `GET /api/requests/{id}`를 추가했다.
  - 구간 ③: 서버를 켜고 Postman으로 네 번 호출했다.
  - 없는 요청을 조회하면 `RequestNotFoundException`을 던지기로 했다. "없는 행위자"와 달리 이 경우는 끝까지 남고, M2-5에서 404로 연결할 때 다른 예외와 구분해야 하기 때문이다.
- 확인한 것:
  - 서비스 테스트 `get_returnsRequest`: 만든 요청을 id로 조회하면 id, 작성자, 제목, 상태가 같다.
  - 서비스 테스트 `get_unknown_fails`: 없는 id(999999)면 `RequestNotFoundException`이 난다.
  - 서비스 테스트 `listMine_returnsOnlyOwnRequestNewestFirst`: 내가 두 건, 다른 사람이 한 건을 만들었을 때 내 목록은 2건이고, 나중에 만든 것이 앞이고, 모든 건의 작성자가 나다.
  - 컨트롤러 테스트 `get_returns200AndRequest`: 200이 오고 id, 작성자, 제목, 상태 `DRAFT`가 맞다.
  - 컨트롤러 테스트 `listMine_returns200AndOnlyOwnRequestsNewestFirst`: 200이 오고 목록이 2건이며 앞이 "두 번째 요청", 그다음이 "첫 번째 요청"이다. `/mine`이 `/{id}`에 잡히지 않고 목록으로 간다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL이고 보고서가 25 tests, 0 failures다(기존 20개 + 서비스 3개 + 컨트롤러 2개).
  - Postman (개발 DB에는 `requester1`이 만든 요청 한 건, id 1이 있다):
    - A. `X-Actor-Id: 1`, `GET /api/requests/1` → 그 요청 한 건.
    - B. `X-Actor-Id: 1`, `GET /api/requests/mine` → 그 요청이 든 목록.
    - C. `X-Actor-Id: 2`, `GET /api/requests/mine` → 빈 목록 `[]`.
    - D. `X-Actor-Id: 2`, `GET /api/requests/1` → `200 OK`와 `requester1`의 요청 본문 전체.
  - 서버를 껐다 켠 뒤에도 낮에 만든 요청(`createdAt` 16:57:31)이 그대로 조회됐다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - Postman 호출 A, B, C의 응답 코드. 본문만 확인했다. 응답 코드는 D를 다시 보내서 본 `200 OK`만 직접 확인했다.
  - 없는 id를 HTTP로 조회했을 때의 응답. 500이 될 것으로 예상한다. M2-5에서 404로 바꾼다.
  - 단건 조회 응답에 결재 결과를 포함하는 것(PLAN 6.1). 결재 기능이 아직 없다. M3 이후에 붙인다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 지금 열려 있는 구멍 (계획된 상태, M5에서 막는다):
  - 단건 조회는 행위자를 검사하지 않는다. `get(actorId, requestId)`가 `actorId`를 받기만 하고 쓰지 않는다. Postman 호출 D에서 `requester2`가 `requester1`의 요청을 제목·금액·사유까지 모두 봤다.
  - 목록(`/mine`)에서는 남의 요청이 보이지 않지만, 주소에 id를 직접 적으면 보인다. 요청 id는 1부터 차례로 붙는다.
  - 헤더에 적힌 숫자를 그대로 믿으므로 누구든 다른 사람의 id를 적어 보낼 수 있다(M4에서 바꾼다).
  - M5에서 막은 뒤에는 같은 호출 D가 404가 되어야 한다(D7 추천안 기준, 미결정). 필수 시나리오 4번이다.
- 배운 것:
  - 컨트롤러는 요청을 받고, 서비스는 규칙대로 처리하고, 저장소는 DB에서 꺼내고 넣는다. 나눠 두면 고칠 곳이 한 곳이고 층마다 따로 테스트할 수 있다.
  - Spring Data는 메서드 이름을 끊어 읽어 조회 SQL을 만든다. `findBy` + `RequesterId` + `OrderByIdDesc`.
  - `stream().map(...).toList()`는 목록의 항목을 하나씩 다른 모양으로 바꿔 새 목록을 만든다. 셋 다 Java가 주는 메서드이고, 괄호 안의 변환(`ExpenditureResponse::from`)만 직접 만든 것이다.
  - 예외를 던지면 하던 일을 멈추고 부른 쪽에 알린다. `findById`는 있을 수도 없을 수도 있는 상자(`Optional`)를 돌려주고, `orElseThrow`는 비어 있으면 예외를 던진다.
  - `assertThat(...)`은 값을 들고만 있고, 뒤에 붙는 `.isEqualTo(...)` 같은 검사가 실제로 비교한다. 틀리면 `true`/`false`를 돌려주는 것이 아니라 예외를 던져 테스트를 멈춘다.
  - `@GetMapping`의 주소는 클래스의 공통 주소 뒤에 붙는다. 주소 안의 `{id}`는 `@PathVariable`로 받는다. 글자가 정확히 일치하는 주소(`/mine`)가 `{id}`보다 먼저 선택된다.
  - 값은 세 곳으로 실려 온다: 주소(`@PathVariable`), 본문(`@RequestBody`), 헤더.
  - 타입(`Long`, `List<...>`)은 선언할 때 쓰고, 메서드를 부를 때 괄호 안에는 값(변수 이름)을 넣는다.
  - 목록의 자리는 0부터 센다. `[0]`이 맨 앞이다.
  - 여러 줄에 걸친 한 문장은 세미콜론이 맨 끝에 하나만 있다.
  - 테스트용 도구(`MockMvc` 등)는 `src/test`에서만 쓸 수 있다. `src/main`의 파일에서 가져오면 컴파일되지 않는다.
  - JSON에서 중괄호 `{ }`는 한 건, 대괄호 `[ ]`는 목록이다. 결과가 없으면 오류가 아니라 200과 빈 목록 `[]`이 온다.
- 문제가 있었다면:
  - 서비스 테스트의 기대값을 `hasSize(3)`으로, 순서를 `first`가 앞으로 적었다 → `./gradlew test`에서 23개 중 하나가 `AssertionError at ExpenditureRequestServiceTest.java:99`로 실패했다 → 만든 요청은 세 건이지만 그중 한 건은 다른 사람의 것이라 내 목록은 2건이어야 하고, 정렬이 id 내림차순이라 나중에 만든 것이 앞이어야 했다. 서비스는 맞게 돌려줬고 틀린 쪽은 테스트의 기대값이었다 → `hasSize(2)`, `second`가 앞으로 고쳤다 → 다시 실행해 BUILD SUCCESSFUL.
  - 컨트롤러의 단건 조회에서 `requestService.listMine(actorId, id)`를 불러 빨간 줄이 떴다. 인자를 하나만 받는 메서드에 둘을 넘긴 것이었다. `get(actorId, id)`로 고쳤다.
  - 테스트용 import(`MockMvcRequestBuilders.get`)와 테스트 메서드를 테스트 파일이 아니라 컨트롤러 파일에 넣으려 했다. 리뷰에서 테스트 파일로 옮겼다.
  - 컨트롤러 테스트의 빈칸에 값이 밀려 들어갔고(`value(me)`, `value(2)`), 문장 중간에 세미콜론이 들어갔다. 실행 전 리뷰에서 고쳤다.
- 알아 둘 것:
  - 테스트의 기대값은 "코드가 돌려준 값"이 아니라 "돌려줘야 할 값"으로 적는다. 준비 단계에서 누가 무엇을 만들었는지 세어 보고 적는다.
  - 테스트 제목 "첫 번째 요청", "두 번째 요청"은 만든 순서이고, 목록에서의 자리는 반대다(최근 것이 앞).
  - 빨간 줄이 뜨면 값을 바꿔 보기 전에 마우스를 올려 설명을 먼저 읽는다.
  - Postman 호출 D의 결과는 M5에서 막은 뒤의 결과와 짝이 된다. 포트폴리오에 "차단을 검증했다"고 적을 수 있는 것은 M5의 테스트가 통과한 뒤다.
- 다음에 할 일: M2-3 — 수정 API `PUT /api/requests/{id}`. 수정용 입력 DTO와 엔티티의 수정 메서드부터 만든다.



## 2026-12-26 · M2-3 수정 API
- 한 일:
  - 구간 ①: 수정용 입력 DTO `ExpenditureUpdateRequest`(제목, 집행 구분, 금액, 사유)를 만들었다. 엔티티에 `update(title, category, amount, reason)`를 추가했다. 서비스에 `update(actorId, requestId, body)`를 추가했다. 찾고, 엔티티의 `update`를 부르고, `saveAndFlush`로 반영한 뒤 응답을 만든다.
  - 구간 ②: 컨트롤러에 `PUT /api/requests/{id}`를 추가했다.
  - 구간 ③: 서버를 켜고 Postman으로 두 번 호출했다.
  - 생성용 DTO와 칸이 같지만 수정용 DTO를 따로 두었다. 생성과 수정은 다른 행위이고 나중에 한쪽만 달라질 수 있기 때문이다.
- 확인한 것:
  - 서비스 테스트 `update_changesContentAndKeepsOwnerAndStatus`: 수정한 뒤 `em.clear()`로 메모리를 비우고 다시 조회하면 네 칸이 새 값이고, 작성자와 상태(`DRAFT`)는 그대로다.
  - 서비스 테스트 `update_unknownId_fails`: 없는 id(999999)면 `RequestNotFoundException`이 난다.
  - 컨트롤러 테스트 `update_returns200AndChangedContent`: 200이 오고 네 칸이 보낸 값이며 id, 작성자, 상태는 그대로다.
  - 컨트롤러 테스트 `update_ignoresStatusAndRequesterIdInBody`: 본문에 `"status": "APPROVED"`, `"requesterId": 999999`를 넣어 보내도 200이 오고 상태는 `DRAFT`, 작성자는 원래 사람이다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL이고 보고서가 29 tests, 0 failures다(기존 25개 + 서비스 2개 + 컨트롤러 2개).
  - Postman A (`X-Actor-Id: 1`, `PUT /api/requests/1`): 네 칸이 보낸 값으로 바뀌었다. `createdAt`은 16:57:31 그대로이고 `updatedAt`만 20:44:55로 바뀌었다.
  - Postman B (`X-Actor-Id: 2`, 같은 주소): `200 OK`. 제목, 집행 구분, 금액(1), 사유가 `requester2`가 보낸 값으로 바뀌었다. `requesterId`는 1 그대로다.
  - 서버 로그: 수정 한 번에 `select ... where id=?`와 `update expenditure_requests set ... where id=?`가 나갔다. `update`의 `set` 목록에 `requester_id`와 `created_at`은 없다(`updatable = false`).
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - Postman 호출 A의 응답 코드. 본문만 확인했다. B는 `200 OK`를 직접 봤다.
  - 금액이 빠지거나 0 이하일 때, 제목·사유가 빠졌을 때의 응답. Postman B에서 금액 1은 그대로 받아들여졌다. M2-4에서 다룬다.
  - 없는 id를 HTTP로 수정했을 때의 응답. 500이 될 것으로 예상한다. M2-5에서 404로 바꾼다.
  - DRAFT가 아닌 요청을 수정하는 경우. 제출 기능이 없어 그런 요청을 만들 수 없다. M3에서 막는다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 지금 열려 있는 구멍 (계획된 상태):
  - 수정은 행위자를 검사하지 않는다. `update(actorId, ...)`가 `actorId`를 받기만 하고 쓰지 않는다. Postman B에서 `requester2`가 `requester1`의 요청 내용을 바꿨다. M5에서 막는다(R1).
  - 내용은 남이 바꿨는데 작성자는 원래 사람으로 남고, 누가 바꿨는지는 어디에도 기록되지 않는다. M6의 감사 로그(`REQUEST_UPDATED`)에서 남긴다.
  - 상태를 검사하지 않는다. M3에서 엔티티의 `update` 안에 "DRAFT가 아니면 거절"을 넣는다(R2, R4).
  - M2-2의 구멍(남의 요청 조회)도 그대로다.
- 배운 것:
  - 엔티티에는 setter를 두지 않고 "수정한다"는 뜻의 메서드 하나를 둔다. 바꿀 수 있는 값은 그 메서드가 받는 인자뿐이다. 상태와 작성자는 인자에 없어서 이 길로는 바꿀 수 없다.
  - 수정은 "찾는다 → 고친다 → 반영한다" 세 걸음이다.
  - 수정 시각(`@UpdateTimestamp`)은 DB에 보내는 순간 새 값이 된다. 응답에 새 값을 담으려고 응답을 만들기 전에 `saveAndFlush`로 보냈다.
  - 수정한 직후 조회하면 JPA가 메모리에 들고 있던 객체를 돌려준다. DB에 반영됐는지 보려면 `em.clear()`로 비우고 다시 읽는다.
  - GET은 조회, POST는 새로 만들기, PUT은 있는 것을 고치기에 쓴다. PUT 창구는 주소(`@PathVariable`)와 본문(`@RequestBody`)을 함께 받는다.
  - `DRAFT`는 "초안", 작성 중이라 아직 제출하지 않은 상태다. draw(끌다, 그리다)와 뿌리가 같다.
  - `updatable = false`가 붙은 칸은 `update` SQL의 `set` 목록에서 빠진다.
- 문제가 있었다면:
  - 없다. 이번 단계의 빈칸은 모두 한 번에 맞았고 테스트 실패도 없었다.
- 알아 둘 것:
  - 개발 DB의 요청 1번은 Postman B가 바꾼 값("다른 사람이 고친 제목", 금액 1)으로 남아 있다. 가상 데이터다.
  - 수정의 구멍은 조회의 구멍보다 무겁다. 데이터가 틀려지고 흔적이 남지 않는다.
- 다음에 할 일: M2-4 — 입력 검증과 400 응답. 생성용·수정용 DTO에 검증 규칙(제목·사유 필수, 금액 1 이상 100억 이하)을 붙이는 것부터 한다. 곁들여 BigDecimal 실험(PLAN 5.4)을 한다.


## 2026-12-27 · M2-4 구간 ①② 입력 검증과 금액 타입 실험
- 한 일:
  - 구간 ①(2026-12-26): 입력용 DTO 두 개(`ExpenditureCreateRequest`, `ExpenditureUpdateRequest`)의 칸에 검증 규칙을 붙였다. 제목 `@NotBlank @Size(max = 100)`, 집행 구분 `@NotNull`, 금액 `@NotNull @Min(1) @Max(10_000_000_000L)`, 사유 `@NotBlank @Size(max = 1000)`. 컨트롤러의 `create`와 `update`에서 본문을 받는 자리에 `@Valid`를 붙였다.
  - 구간 ①: `ExpenditureRequestControllerTest`에 검증 테스트 여섯 개와, 생성 요청을 보내는 도우미 `postAs`를 추가했다.
  - 구간 ②(2026-12-27): `experiment` 패키지(test)에 `MoneyTypeExperimentTest`를 만들었다. 테스트 네 개다. PLAN 5.4가 정한 BigDecimal 실험이다.
  - 제목 100자와 사유 1000자는 엔티티의 컬럼 길이에 맞췄다. 금액 1원 이상 100억 원 이하는 PLAN 6.3의 값이다.
- 확인한 것:
  - `create_amountZero_returns400`: 금액 0원이면 400이고 요청은 0건이다.
  - `create_amountMissing_returns400`: 금액 칸을 빼면 400이고 0건이다. M2-1에서 남긴 빈틈(금액이 `null`이면 `NullPointerException`이 날 것)이 닫혔다.
  - `create_blankTitle_returns400`: 제목이 공백 세 칸이면 400이고 0건이다.
  - `create_amountOverMax_returns400`: 금액이 10000000001(100억 + 1)이면 400이고 0건이다.
  - `create_amountAtMax_returns201`: 금액이 10000000000(정확히 100억)이면 201이고 1건이다.
  - `update_amountZero_returns400AndKeepsContent`: 금액 0원으로 수정하면 400이고, 제목은 수정 전의 "노트북 구매" 그대로다.
  - 두 DTO의 금액 규칙이 모두 `@Min(1) @Max(10_000_000_000L)`인 것을 `grep`으로 확인했다. 수정용 DTO의 상한은 테스트가 아니라 이 방법으로만 확인했다.
  - `MoneyTypeExperimentTest`: `0.1 + 0.2 == 0.3`은 거짓이다. `new BigDecimal(0.1)`과 `new BigDecimal("0.1")`은 `equals`로 다르다. `new BigDecimal("1000")`과 `new BigDecimal("1000.00")`은 `equals`로 다르고 `compareTo`는 0이다. `long` 1000과 1000은 `==`로 같다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL이고 보고서가 39 tests, 0 failures다(기존 29개 + 검증 6개 + 실험 4개).
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - PLAN 8.4의 테스트 목록 중 음수 금액과 사유 누락. 규칙 표시는 붙어 있지만 테스트가 없다. M2를 완료로 정하기 전에 넣는다.
  - 집행 구분 누락, 제목·사유의 글자 수 초과, 하한의 안쪽 경계(금액 1원), 수정용 DTO의 나머지 규칙.
  - 금액에 소수(예: 1500000.9)를 보냈을 때. 거절되는지, 소수점 아래가 버려진 채 저장되는지 모른다.
  - 없는 집행 구분 값, 숫자가 아닌 금액, 깨진 JSON을 보냈을 때의 응답.
  - 400 응답의 본문 모양. 응답 코드만 확인했다. 공통 모양은 M2-5에서 만든다.
  - Postman으로 400을 직접 보는 것(구간 ③).
  - 실험 테스트가 `System.out.println`으로 찍은 값. 보고서의 Standard output을 열어 보지 않았다. 참과 거짓은 테스트 통과로 확인했다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 400은 보낸 쪽의 입력이 잘못됐다는 뜻이고 500은 서버가 잘못했다는 뜻이다. 입력 오류는 400이어야 한다.
  - 검증은 두 조각이 다 있어야 돈다. DTO의 규칙 표시는 규칙을 적어 둘 뿐이고, 컨트롤러의 `@Valid`가 실제로 검사를 시킨다.
  - `@NotNull`은 값이 빠진 것을 막고, `@NotBlank`는 빠진 것과 빈 글자와 공백만 있는 것을 막는다.
  - 검증에 걸리면 컨트롤러 메서드 안의 코드는 실행되지 않는다. 서비스와 DB에 닿지 않는다.
  - 경계가 있는 규칙은 경계의 바로 안쪽과 바로 바깥쪽을 함께 확인한다.
  - 숫자의 밑줄은 자릿수를 읽기 좋게 끊는 표시다. 세 자리씩 끊으면 밑줄 셋이 십억이다.
  - 같은 준비 코드는 도우미 메서드로 묶을 수 있다.
  - `double`은 0.1을 정확히 담지 못한다. `BigDecimal`은 글자로 만들어야 정확하고, 크기 비교는 `compareTo`로 한다. `equals`는 소수 자릿수까지 본다.
  - `compareTo`는 참·거짓이 아니라 숫자를 돌려준다. 0이면 크기가 같다.
  - `assertThat(질문).isTrue()`는 "질문이 참이어야 한다"로 읽는다. 괄호 안이 질문이고 뒤가 답이다.
  - 금액을 `long`으로 정한 이유(D1): 원화는 원 아래 단위가 없고, 이 프로젝트는 금액을 저장하고 비교하기만 한다. 정수에는 위의 함정이 없다.
- 문제가 있었다면:
  - 금액 상한을 `@Max(10_000_000L)`(1천만)로 적었다 → 컴파일과 기존 테스트 29개는 통과했다. 상한을 확인하는 테스트가 없었기 때문이다 → 리뷰에서 PLAN 6.3의 100억과 자릿수가 다르다는 것을 보고 두 DTO를 `10_000_000_000L`로 고쳤다 → 그 뒤에 쓴 `create_amountAtMax_returns201`(정확히 100억이면 201)이 통과했다.
  - 거절된 수정을 확인하는 테스트의 기대값을 수정 후의 제목 "노트북 수리"로 적었다 → `./gradlew test`에서 35개 중 하나가 `AssertionFailedError at ExpenditureRequestControllerTest.java:280`으로 실패했다 → 금액이 0원이라 검증에서 거절됐고, DB의 제목은 수정 전 그대로였다. 서버는 맞게 동작했고 틀린 쪽은 테스트의 기대값이었다 → "노트북 구매"로 고쳤다 → 다시 실행해 BUILD SUCCESSFUL.
  - 금액 타입 실험의 네 질문을 처음에는 모두 "같다"로 예상했다. 실행하기 전에 설명을 듣고 셋을 "다르다"로 고쳤다. 그 과정에서 `equals`와 `compareTo` 두 줄의 답을 서로 바꿔 적었고, 리뷰에서 바로잡았다. 틀린 상태로는 실행하지 않았다.
- 알아 둘 것:
  - 거절된 요청의 기대값은 "바뀌기 전 그대로"다.
  - 컴파일과 테스트가 통과해도 계획의 값과 다를 수 있다. 확인하는 테스트가 없는 값은 계획과 직접 대조한다.
  - 수정용 DTO의 import는 `jakarta.validation.constraints.*` 한 줄로 묶여 있다. 동작은 같다.
  - 금액 타입 실험을 마쳤으므로 PLAN 0장의 D1 "선택 이유" 칸을 쓸 수 있다. 직접 쓴다.
- 다음에 할 일: M2-4 구간 ③ — 서버를 켜고 Postman으로 금액 0원인 생성 요청을 보내 400을 직접 본다. 그 뒤 빠진 검증 테스트(음수 금액, 사유 누락)를 넣는다.
## 2026-12-27 · M2-4 구간 ③ Postman으로 오류 응답 직접 보기
- 한 일:
  - `DOMAIN_RULES.md` 머리표에 근거 법령, 함께 본 계약예규, 절차 서술의 성격을 적었다(`f0171a6`). 본문은 바꾸지 않았다.
  - local DB의 시드 계정 id를 조회했다. requester1 = 1, requester2 = 2, approver1 = 3, dual1 = 4, auditor1 = 5.
  - 서버를 켜고 Postman으로 잘못된 요청 열세 가지를 하나씩 보냈다. 코드는 바꾸지 않았다. 고치기 전의 동작을 남기는 것이 목적이다.
  - 화면 캡처와 DB 조회 결과는 저장소 밖(`~/sfas-evidence`)에 두었다.
- 확인한 것 (모두 Postman에서 직접 본 응답이다. 따로 적지 않으면 헤더는 `X-Actor-Id: 1`):

  | # | 호출 | 응답 |
  |---|---|---|
  | 가-1 | `POST /api/requests`, 금액 0 | 400 |
  | 가-2 | `GET /api/requests/999999` (없는 id) | 500 |
  | 가-3 | `PUT /api/requests/999999` (없는 id, 본문은 정상) | 500 |
  | 가-4 | `GET /api/requests/1`, 헤더 없음 | 500 |
  | 가-5 | `GET /api/requests/1`, `X-Actor-Id: abc` | 500 |
  | 가-6 | `POST /api/requests`, `X-Actor-Id: 999999` (없는 사용자) | 500, 저장된 요청 없음 |
  | 가-7 | `POST`, 금액 `1500000.9` | 201, 응답과 DB의 금액이 1500000 |
  | 가-8a | `POST`, 집행 구분 `"FOO"` | 400 |
  | 가-8b | `POST`, 금액 `"abc"` | 400 |
  | 가-8c | `POST`, 금액 `"1500000"` (따옴표로 감싼 숫자) | 201, 금액 1500000 |
  | 가-8d | `POST`, 끊긴 JSON (`{"title":`) | 400 |
  | 가-8e | `POST`, 본문 없음 | 400 |
  | 가-8f | `GET /api/requests/abc` | 400 |

  - 400, 405, 500 응답의 본문은 모두 `timestamp`, `status`, `error`, `path` 네 칸뿐이다. 어느 칸이 왜 틀렸는지는 응답에 없다.
  - 가-1의 서버 로그에는 이유가 있다. `WARN` 한 줄에 `MethodArgumentNotValidException`, 칸 이름 `amount`, 거절된 값 0, "1 이상이어야 합니다"가 찍혔다.
  - 가-2의 서버 로그에는 조회 SQL 한 줄 뒤에 `ERROR`와 `RequestNotFoundException: 요청을 찾을 수 없습니다: 999999`가 찍혔다. 이 문장은 응답에 나가지 않았다.
  - 가-6 뒤에 DB를 조회하니 요청은 1번 하나뿐이었다. 가-7 뒤에는 2번이 생겼고 `amount`가 1500000이었다.
  - 받지 않는 방식으로 부르면 405다. `PUT /api/requests`가 405였고 응답 헤더에 `Allow: POST`가 있었다. `POST /api/requests/abc`도 405였다.
  - 주소 끝에 `/`를 붙인 `PUT /api/requests/`는 404였다.
- 확인하지 않은 것:
  - 가-3부터 가-6까지의 서버 로그. 응답만 보았다. 원인이 어떤 예외인지는 코드를 읽어 아는 것이고 로그로 확인하지 않았다.
  - 가-7과 가-8c가 왜 받아들여지는지. JSON을 자바 객체로 바꾸는 단계에서 소수를 정수로, 글자를 숫자로 바꾼 것으로 예상한다. 확인하지 않았다.
  - Postman으로 음수 금액과 사유 누락을 보내는 것. 자동화 테스트도 아직 없다.
  - 남의 요청 조회·수정, 승인자·감사자 계정으로 생성하기 같은 접근 제어 쪽 호출(나 묶음). M4 전에 찍는다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
  - 이번 구간에는 테스트를 추가하지 않았다. 테스트는 39개 그대로다.
- 배운 것:
  - 응답 코드는 원인의 종류를 나눈다. 400은 입력이 틀렸다, 404는 그런 주소가 없다, 405는 주소는 있는데 그 방식은 받지 않는다, 500은 서버 쪽 오류다.
  - `/api/requests`와 `/api/requests/`는 다른 주소다.
  - 405 응답의 `Allow` 헤더는 그 주소가 받는 방식을 알려 준다.
  - 스프링의 기본 오류 응답은 내부 정보를 내보내지 않는다. 대신 보낸 사람이 무엇을 고쳐야 하는지도 알려 주지 않는다. 자세한 이유는 서버 로그에만 남는다.
  - 400과 405는 서버 로그에 `WARN` 한 줄로 남고, 500은 `ERROR`와 긴 호출 기록으로 남는다.
  - Postman은 방식, 주소, 헤더, 본문을 다음 호출까지 그대로 둔다. 보내기 전에 네 가지를 다시 본다.
  - 응답의 `timestamp`가 바뀌지 않았으면 새로 보낸 것이 아니다.
- 문제가 있었다면:
  - 금액에 `1500000.9`를 보냈다 → 400을 기대했는데 201이 왔고, 응답과 DB의 금액이 1500000이었다. 소수점 아래가 알림 없이 버려졌다 → 원인은 아직 확인하지 않았다(위 "확인하지 않은 것") → 고치지 않았다. 다음 구간에서 실패하는 테스트를 먼저 쓰고 고친다.
  - 첫 호출(가-1)에서 400이 아니라 405가 왔다 → Postman의 방식이 `PUT`으로 되어 있었다. 서버 로그에 `Request method 'PUT' is not supported`가 있었다 → `POST`로 바꿔 400을 받았다.
  - 가-8f에서 방식을 `GET`으로 바꾼 뒤에도 405 화면이 그대로였다 → `timestamp`가 앞의 것과 같았다. Send를 누르지 않은 것이었다 → Send를 누르니 400이 왔다.
- 알아 둘 것:
  - 원인이 다른 네 가지(없는 요청, 헤더 없음, 숫자가 아닌 헤더, 없는 사용자)가 모두 같은 500으로 보인다. 받는 쪽은 구분할 수 없다. M2-5의 공통 오류 응답에서 나눈다.
  - 가-8c(따옴표로 감싼 숫자)를 막을지는 가-7을 고칠 때 함께 정한다.
  - 개발 DB에 시험용 요청 2번("소수 금액 시험")과 3번("따옴표 금액 시험")이 남아 있다. 지우지 않았다(R10).
  - 캡처에는 Postman 작업 공간 이름과 Mac 계정 이름이 보인다. 공개할 때는 잘라 낸다.
- 다음에 할 일: `ExpenditureRequestControllerTest`에 금액 `1500000.9`를 보내면 400이어야 한다는 테스트를 쓴다. 지금은 201이 오므로 실패하는 것이 맞다. 실패를 본 뒤 고치는 방법을 정한다. 이어서 음수 금액, 사유 누락, 금액 1원 테스트를 넣는다.

## 2026-12-27 · M2-4 구간 ④ 소수 금액 거절
- 한 일:
  - `ExpenditureRequestControllerTest`에 `create_amountWithDecimal_returns400`을 추가했다. 금액 `1500000.9`를 보내면 400이고 저장된 요청이 0건이어야 한다는 테스트다.
  - 고치기 전에 먼저 실행해 실패하는 것을 보았다.
  - `application.yaml`의 공통 구역에 `spring.jackson.deserialization.accept-float-as-int: false`를 넣었다. 테스트 코드와 설정을 한 커밋(`21da526`)에 넣었다.
  - 고치는 방법은 둘을 비교해 골랐다. 고른 것: JSON을 자바 객체로 바꾸는 단계의 설정으로 막는다. 고르지 않은 것: 금액을 `BigDecimal`로 받아 검증 규칙으로 막는다. 이유: 바꾸는 곳이 설정 세 줄뿐이고, 앱 전체의 정수 칸에 적용되고, DTO의 금액 타입(D1의 `long`)을 그대로 둔다.
  - 따옴표로 감싼 숫자(`"amount": "1500000"`, 앞 구간의 가-8c)는 막지 않기로 했다. 이유: 보낸 값과 저장되는 값이 같다. 소수 금액은 값이 달라지는 문제였고 이쪽은 표기만 다르다.
- 확인한 것:
  - 설정을 넣기 전: `./gradlew test --tests "*ExpenditureRequestControllerTest"`가 13 tests completed, 1 failed였다. 실패한 것은 새 테스트 하나였고 위치는 `ExpenditureRequestControllerTest.java:292`(`status().isBadRequest()` 줄)였다.
  - 설정을 넣은 뒤: 같은 명령이 BUILD SUCCESSFUL이었다. 소수 금액이 400으로 거절되고 요청은 0건이다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL이고 보고서가 40 tests, 0 failures다(기존 39개 + 1개). 이 설정이 기존 테스트 39개에 영향을 주지 않았다.
  - 앞 구간에서 "확인하지 않은 것"으로 남긴 가-7의 원인: 소수점 아래는 검증 단계가 아니라 JSON을 자바 객체로 바꾸는 단계에서 버려졌다. 설정 하나를 바꾸기 전과 후에 같은 테스트의 결과가 달라진 것으로 확인했다.
  - 커밋 전 `git --no-pager diff --stat`이 2 files changed, 17 insertions(+)였다. 삭제된 줄은 없었다.
- 확인하지 않은 것:
  - 금액 `1500000.0`처럼 소수점 아래가 0인 값. 거절될 것으로 예상하지만 보내지 않았다.
  - 수정(`PUT`)에 소수 금액을 보냈을 때. 같은 설정이 적용되지만 테스트가 없다.
  - 서버를 켜고 Postman으로 소수 금액을 다시 보내는 것. 자동화 테스트로만 확인했다.
  - 실패한 테스트의 보고서에 찍힌 문장(기대 400, 실제 201). 터미널의 줄 번호까지만 보았다.
  - 따옴표로 감싼 숫자가 지금도 201인지. 막지 않기로 정했을 뿐이고 자동화 테스트는 없다.
  - 음수 금액, 사유 누락, 금액 1원. 다음 구간에서 넣는다.
  - 소수 금액으로 거절됐을 때의 400 응답 본문. 응답 코드만 확인했다. 공통 모양은 M2-5에서 만든다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 요청 본문은 두 단계를 거친다. 먼저 JSON 글자를 자바 객체로 바꾸고(변환), 그다음 그 객체에 규칙을 적용한다(검증). 변환에서 값이 바뀌면 검증은 바뀐 값을 본다.
  - 변환은 Jackson이라는 라이브러리가 한다. `@RequestBody`만 붙여도 JSON이 DTO로 들어온 것이 이 덕분이다. 설정은 `spring.jackson` 아래에 적는다.
  - 고치기 전에 실패하는 테스트를 먼저 쓴다. 지금 실패하는 것이 "이 테스트가 그 문제를 잡는다"는 증거이고, 고친 뒤 통과하는 것이 "문제가 닫혔다"는 증거다.
  - 테스트의 기대값에는 지금 일어나는 일이 아니라 일어나야 하는 일을 적는다.
  - 테스트는 처음 틀린 줄에서 멈춘다. 그 아래의 확인 줄은 실행되지 않는다.
  - `count()`가 돌려주는 타입은 스프링이 정한 `long`이다. 그래서 비교하는 값에 `L`을 붙인다.
  - `Caused by`가 이어질 때는 맨 아래 줄이 원인이다.
  - 설정을 읽지 못하면 서버가 시작하지 못하고, 그 클래스의 테스트가 모두 실패한다.
  - YAML은 줄 끝에 `;`를 붙이지 않는다. 붙이면 값의 일부가 된다.
  - `application.yaml`의 공통 구역은 모든 프로필이 읽는다. local 구역에만 넣으면 테스트에는 적용되지 않는다.
- 문제가 있었다면:
  - (앞 구간에서 이어짐) 금액 `1500000.9`가 201로 받아들여지고 1500000으로 저장됐다 → JSON을 자바 객체로 바꾸는 단계가 기본 설정에서 소수를 정수 칸에 넣으며 소수점 아래를 버렸다. 검증 규칙(`@Min`, `@Max`)은 이미 바뀐 값을 보았다 → `accept-float-as-int: false`로 그 변환을 받아들이지 않게 했다 → 먼저 써 둔 실패 테스트가 통과했고 전체 40개가 통과했다.
  - 새 테스트의 건수 기대값을 `1L`로 적었다 → 지금 서버의 동작(1건 저장)을 적은 것이었다. 이 상태로 실행했어도 앞줄에서 멈추므로 드러나지 않았을 것이다 → 리뷰에서 `0L`로 고쳤다. 틀린 상태로는 실행하지 않았다.
  - 설정값 끝에 `;`를 붙였다 → 13개가 모두 실패했다. 기록의 맨 아래가 `IllegalArgumentException at StringToBooleanConverter.java:55`였다 → 글자를 참·거짓으로 바꾸지 못해 서버가 시작하지 못한 것이었다 → `;`를 지우고 다시 실행해 BUILD SUCCESSFUL.
- 알아 둘 것:
  - 이 설정은 금액뿐 아니라 앱 전체의 정수 칸에 적용된다.
  - 개발 DB의 요청 2번("소수 금액 시험")은 고치기 전에 만들어진 것이라 금액 1500000으로 남아 있다. 가상 데이터다.
  - 변환 단계에서 거절된 요청은 검증 단계에서 거절된 요청과 서버 로그의 예외가 다를 것이다. M2-5에서 공통 오류 응답을 만들 때 둘을 함께 다룬다.
- 다음에 할 일: `ExpenditureRequestControllerTest`에 음수 금액이면 400이라는 테스트(`create_amountNegative_returns400`)를 쓴다. 이어서 사유 누락, 금액 1원(201) 테스트를 넣는다. 셋 모두 처음부터 통과할 것으로 예상한다.

## 2026-12-27 · M2-4 구간 ⑤ 빠진 검증 테스트 (음수 금액, 사유 누락, 금액 1원)
- 한 일:
  - `ExpenditureRequestControllerTest`에 테스트 세 개를 추가했다(`89c78b0`). 서버 코드는 바꾸지 않았다. 이미 붙어 있는 규칙이 동작하는지 기록으로 남기는 테스트다.
  - `create_amountNegative_returns400`: 금액 `-1`.
  - `create_reasonMissing_returns400`: 사유 칸이 없는 본문. 나머지 칸은 정상 값이다.
  - `create_amountAtMin_returns201`: 금액 `1`.
- 확인한 것:
  - 금액이 -1이면 400이고 요청은 0건이다.
  - 사유 칸을 빼면 400이고 0건이다.
  - 금액이 정확히 1원이면 201이고 1건이다. 하한의 경계가 0원(400)과 1원(201)으로 짝이 맞았다. 상한은 구간 ①에서 100억(201)과 100억 + 1(400)로 맞춰 두었다.
  - `./gradlew test --tests "*ExpenditureRequestControllerTest"`가 BUILD SUCCESSFUL이었다.
  - 전체 `./gradlew test`의 보고서가 43 tests, 0 failures다(기존 40개 + 3개). `ExpenditureRequestControllerTest`는 16개다.
  - 커밋이 1 file changed, 41 insertions(+)였고 삭제된 줄은 없었다. 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
  - PLAN 8.4의 테스트 목록 중 구간 ①②에서 빠져 있던 음수 금액과 사유 누락이 들어갔다.
- 확인하지 않은 것:
  - 400의 이유. 테스트는 응답 코드만 본다. 음수 금액이 `@Min(1)` 때문에, 사유 누락이 `@NotBlank` 때문에 거절됐다는 것은 보내는 JSON을 눈으로 대조해 판단한 것이고, 테스트나 서버 로그로 확인하지 않았다.
  - 사유가 빈 글자나 공백뿐일 때. 칸이 아예 없는 경우만 테스트했다.
  - 집행 구분 누락, 제목·사유의 글자 수 초과.
  - 수정용 DTO의 규칙. 수정에서 확인한 것은 금액 0원 하나다.
  - Postman으로 음수 금액과 사유 누락을 보내는 것.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - `L`은 자바 코드의 표기다. JSON에는 없다. `"""` 안쪽은 자바 코드가 아니라 서버로 보내는 글자다.
  - 규칙 하나를 확인하는 테스트는 그 칸만 틀리게 하고 나머지 칸은 정상으로 둔다. 두 칸이 틀리면 어느 규칙이 거절했는지 알 수 없다.
  - 응답 코드만 보는 테스트는 "거절됐다"는 확인할 수 있지만 "그 이유로 거절됐다"는 확인하지 못한다.
  - 고칠 문제가 있을 때는 실패하는 테스트를 먼저 쓴다. 이미 있는 규칙을 기록하는 테스트는 처음부터 통과하는 것이 맞다.
- 문제가 있었다면:
  - 음수 금액 테스트의 금액을 `-1L`로 적었고, 사유 누락 테스트의 금액도 `-1L`로 적었다 → `-1L`은 JSON으로 읽을 수 없는 글자라서, 그대로 실행했다면 변환 단계에서 깨진 JSON으로 거절돼 400이 왔을 것이다. 테스트는 통과하지만 확인하려던 규칙(`@Min(1)`, 사유의 `@NotBlank`)에는 닿지 않는다 → 리뷰에서 `-1`과 `1500000`으로 고쳤다. 틀린 상태로는 실행하지 않았다 → 고친 뒤 16개가 통과했다.
- 알아 둘 것:
  - 틀린 테스트도 통과할 수 있다. 400을 기대하는 테스트는 보내는 본문을 한 글자씩 대조한다.
  - M2-5에서 오류 응답에 이유를 담으면, 테스트가 응답 코드와 함께 이유도 확인할 수 있다. 그때 이 구간의 테스트에 확인 줄을 보탤지 정한다.
- 다음에 할 일: M2-5(공통 오류 응답)를 시작하기 전에 프로젝트 문서 `preview-m2-5-m3.md`의 A5(Q-A ~ Q-D)를 읽는다. M2-5의 첫 동작은 그 네 질문의 답을 정하는 것이다.

## 2026-12-27 · M2-5 구간 ① 없는 요청은 404, 공통 오류 응답의 첫 모양
- 한 일:
  - M2-5를 시작하며 네 가지를 정했다.
    - Q-A: 오류 응답은 `code`와 `message`만 담는다. 틀린 칸의 목록은 담지 않는다. 나중에 더해도 기존 응답이 깨지지 않는다.
    - Q-B: 임시 헤더 `X-Actor-Id`의 문제 셋(헤더 없음, 숫자가 아닌 값, 없는 사용자)은 따로 처리하지 않고 500에 맡긴다. 임시 헤더는 M4에서 사라진다. `IllegalArgumentException`을 통째로 400으로 묶지 않는다.
    - Q-C: 404의 `message`는 고정 문구다. 요청 id는 응답에 넣지 않는다.
    - Q-D: `code`는 `VALIDATION_FAILED`, `MALFORMED_REQUEST`, `REQUEST_NOT_FOUND`, `INTERNAL_ERROR` 네 개로 한다. 400을 검증 규칙 위반과 본문을 읽지 못한 경우로 나눈다.
  - `ExpenditureRequestControllerTest`에 `get_notFound_returns404`를 먼저 썼다. 서버 코드를 고치기 전에 실행해 실패하는 것을 보았다.
  - `error` 패키지를 만들고 `ErrorResponse`(record, 칸은 `code`와 `message`)와 `GlobalExceptionHandler`를 넣었다. `GlobalExceptionHandler`는 `RequestNotFoundException`을 받아 404와 `ErrorResponse`로 답한다.
  - `update_notFound_returns404`를 추가했다. 본문은 네 칸 모두 정상 값이다.
  - 세 파일을 한 커밋(`ff32a39`)에 넣었다. 서비스, 컨트롤러, `RequestNotFoundException`은 바꾸지 않았다.
- 확인한 것:
  - 고치기 전: `./gradlew test --tests "*ExpenditureRequestControllerTest"`가 17 tests completed, 1 failed였다. 실패한 것은 새 테스트 하나였고, `ServletException at ExpenditureRequestControllerTest.java:112`와 `Caused by: ...RequestNotFoundException`이 찍혔다. 112번 줄은 `mockMvc.perform(...)`이다.
  - `GlobalExceptionHandler`를 넣은 뒤: 같은 명령이 BUILD SUCCESSFUL이었다. 없는 id(999999) 조회가 404이고 본문의 `code`가 `REQUEST_NOT_FOUND`, `message`가 `요청을 찾을 수 없습니다`다.
  - 없는 id 수정도 404이고 `code`와 `message`가 같다.
  - 전체 `./gradlew test`의 보고서가 45 tests, 0 failures다(기존 43개 + 2개). `ExpenditureRequestControllerTest`는 18개다.
  - 커밋 전 `git status`에 테스트 파일 수정 하나와 새 폴더 `error/`만 나왔다. `git --no-pager diff --cached --stat`이 3 files changed, 50 insertions(+)였고 삭제된 줄은 없었다.
  - 커밋과 push 때 훅이 `Secret check passed.`를 출력했다. (구간 ② 기록 때 터미널 출력으로 확인해 옮겨 적었다.)
- 확인하지 않은 것:
  - 실제 서버(Postman)에서의 404 응답. 자동화 테스트로만 확인했다. 구간 ③의 가-2, 가-3을 다시 보내 전과 후를 비교하는 일이 남았다.
  - 예외를 받아 처리한 뒤에도 서버 로그에 요청 id가 남는지. 구간 ③에서는 `ERROR`와 함께 찍혔다.
  - 400과 500의 응답 본문. 아직 스프링의 기본 모양(`timestamp`, `status`, `error`, `path`)이다.
  - 임시 헤더 문제 셋이 지금도 500인지. 바꾼 것이 없어 그대로일 것으로 예상하지만 다시 보내지 않았다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 서비스가 던진 예외는 컨트롤러를 지나 위로 올라간다. 받는 곳이 없으면 실제 서버는 500으로 답한다.
  - `@RestControllerAdvice`를 붙인 클래스는 모든 컨트롤러에서 올라온 예외를 받는다. `@ExceptionHandler(예외.class)`를 붙인 메서드가 그 종류의 예외를 맡는다.
  - 한 메서드 안에서 자리가 나뉜다. `@ExceptionHandler`와 매개변수에는 들어오는 예외를, 반환 타입에는 나가는 응답을 적는다.
  - 서비스는 HTTP를 몰라도 된다. "요청이 없다"는 사실만 예외로 알리고, 그것이 404라는 것은 한 곳이 정한다.
  - 테스트용 MockMvc는 받는 곳 없는 예외를 500 응답으로 바꾸지 않고 테스트까지 그대로 올려 보낸다. 그래서 고치기 전의 실패가 "기대 404, 실제 500"이 아니라 `ServletException`이었다.
  - 성공 응답과 오류 응답은 본문의 모양이 다르다. `status`(`DRAFT` 등)는 찾은 요청의 상태이고, `code`는 오류의 종류다. 요청을 찾지 못하면 상태도 없다.
  - 실제 서버가 쓰는 코드는 `src/main`에, 그것을 확인하는 코드는 `src/test`에 둔다.
  - 같은 패키지의 클래스는 import하지 않는다. 같은 이름의 다른 클래스를 import하면 그 파일에서는 import한 쪽이 쓰인다.
- 문제가 있었다면:
  - `GlobalExceptionHandler`에서 `@ExceptionHandler`에 `ErrorResponse.class`를 적었고, 그러면서 스프링의 `org.springframework.web.ErrorResponse`가 import됐다 → 받을 예외를 적는 자리에 돌려줄 응답을 적은 것이고, import 때문에 직접 만든 record가 가려졌다 → 리뷰에서 `RequestNotFoundException.class`로 고치고 import 줄을 지웠다. 틀린 상태로는 실행하지 않았다 → 고친 뒤 17개가 통과했다.
  - `update_notFound_returns404`의 `code` 기대값을 `DRAFT`로 적었다 → 18 tests completed, 1 failed였고 `AssertionError at ExpenditureRequestControllerTest.java:101`이었다. 앞줄(`status().isNotFound()`)은 통과했으므로 서버는 맞게 답했고 테스트의 기대값이 틀린 것이었다 → `REQUEST_NOT_FOUND`로 고쳤다 → 18개가 통과했다.
- 알아 둘 것:
  - 스프링에도 `ErrorResponse`라는 이름의 타입이 있다. 자동 완성에서 `io.github.drugjangsu.sfas.error` 쪽을 고른다.
  - `GlobalExceptionHandler`의 매개변수 `e`는 일부러 쓰지 않는다. `e.getMessage()`에는 요청 id가 붙어 있다.
  - `update_notFound_returns404`는 파일에서 생성 테스트와 조회 테스트 사이에 있다. 수정 테스트 쪽으로 옮기는 것은 하지 않았다.
  - 응답 코드만 보는 테스트였다면 `code`를 `DRAFT`로 적은 실수가 드러나지 않았을 것이다. `code` 확인 줄이 실제로 걸러 냈다.
- 다음에 할 일: M2-5 구간 ②. `create_amountZero_returns400`에 `code`가 `VALIDATION_FAILED`라는 확인 줄을 먼저 넣고 실행해 실패하는 것을 본다. 그다음 `GlobalExceptionHandler`에 검증 실패를 받는 메서드를 더한다.

## 2026-12-27 · M2-5 구간 ② 400을 검증 실패와 변환 실패로 나누기
- 한 일:
  - `create_amountZero_returns400`에 `code`가 `VALIDATION_FAILED`라는 확인 줄을 먼저 넣고 실행해 실패하는 것을 보았다.
  - `GlobalExceptionHandler`에 `handleValidationFailed`를 넣었다. `MethodArgumentNotValidException`을 받아 400과 `VALIDATION_FAILED`로 답한다. `message`는 고정 문구 `입력값이 올바르지 않습니다`다.
  - 400을 기대하는 나머지 테스트 일곱 개에 `code` 확인 줄을 넣었다. 검증 단계에서 거절되는 여섯 개(금액 누락, 제목 공백, 100억 초과, 수정의 금액 0, 음수 금액, 사유 누락)는 `VALIDATION_FAILED`, 변환 단계에서 거절되는 소수 금액은 `MALFORMED_REQUEST`다.
  - 소수 금액 테스트가 실패하는 것을 본 뒤 `handleMalformedRequest`를 넣었다. `HttpMessageNotReadableException`을 받아 400과 `MALFORMED_REQUEST`로 답한다. `message`는 고정 문구 `요청 본문을 읽을 수 없습니다`다.
  - 두 파일을 한 커밋(`f54cc53`)에 넣었다. 테스트는 새로 만들지 않았고 기존 테스트 여덟 개에 확인 줄을 보탰다.
- 확인한 것:
  - `handleValidationFailed`를 넣기 전: 18 tests completed, 1 failed. `create_amountZero_returns400`이 `AssertionError at ExpenditureRequestControllerTest.java:234`였고 그 아래에 `Caused by: java.lang.IllegalArgumentException`이 찍혔다. 233번 줄(`status().isBadRequest()`)은 통과했다.
  - 넣은 뒤: BUILD SUCCESSFUL. 금액 0원이 400이고 `code`가 `VALIDATION_FAILED`다.
  - 검증 단계 여섯 개에 확인 줄을 넣고 실행하니 여섯 개 모두 통과했다. 금액 누락, 제목 공백, 100억 초과, 수정의 금액 0, 음수 금액, 사유 누락이 실제로 검증 규칙 때문에 거절된다. 구간 ⑤(M2-4)에서 "400의 이유를 확인하지 않았다"로 남긴 항목이 음수 금액과 사유 누락에 대해 닫혔다. 다만 어느 칸의 어느 규칙인지까지는 구분하지 않는다(Q-A).
  - `handleMalformedRequest`를 넣기 전: 18 tests completed, 1 failed. `create_amountWithDecimal_returns400`이 `AssertionError at ExpenditureRequestControllerTest.java:327`이었다. 326번 줄은 통과했다.
  - 넣은 뒤: BUILD SUCCESSFUL. 소수 금액이 400이고 `code`가 `MALFORMED_REQUEST`다. 변환 단계에서 올라오는 예외가 `HttpMessageNotReadableException`이라는 예상이 이 통과로 확인됐다.
  - 전체 `./gradlew test`가 BUILD SUCCESSFUL이었다.
  - 커밋 전 `git status`에 수정된 파일 둘만 나왔다. `git --no-pager diff --stat`이 2 files changed, 32 insertions(+), 10 deletions(-)였다. 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
- 확인하지 않은 것:
  - 전체 테스트의 개수. 보고서를 열지 않았다. 테스트를 새로 만들지 않았으므로 45개일 것으로 예상한다.
  - 실패했을 때 보고서에 찍힌 문장. 터미널의 예외 이름과 줄 번호까지만 보았다. 본문이 비어 있어서 실패했다는 것은 그것으로 짐작한 것이다.
  - 400 응답의 `message`. 테스트는 `code`만 확인한다.
  - 깨진 JSON, 없는 집행 구분(`"FOO"`), 글자 금액(`"abc"`), 본문 없음이 `MALFORMED_REQUEST`인지. 소수 금액 하나만 확인했다.
  - 주소의 글자 id(`GET /api/requests/abc`)와 405의 본문. 아직 스프링의 기본 모양일 것이다.
  - 예외를 직접 받게 된 뒤에도 서버 로그에 거절 이유(칸 이름, 거절된 값)가 남는지. M2-4 구간 ③에서는 `WARN` 한 줄로 찍혔다.
  - 실제 서버(Postman)에서의 400 응답.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 요청 본문이 거치는 두 단계(변환, 검증)가 예외도 둘로 나눈다. 변환에서 막히면 `HttpMessageNotReadableException`, 검증에서 막히면 `MethodArgumentNotValidException`이다.
  - `@ExceptionHandler` 안의 예외 이름과 메서드의 매개변수 타입은 같아야 한다.
  - 같은 예외를 받겠다는 메서드가 둘이면 서버가 시작하지 못한다. 어느 쪽에 보낼지 정할 수 없기 때문이다.
  - 테스트가 한두 개가 아니라 전부 한꺼번에 실패하면 테스트가 틀린 것이 아니라 서버가 뜨지 못한 것이다. 맨 위 테스트의 `Caused by` 맨 아래 줄부터 본다.
  - `code` 확인 줄은 "거절됐다"에 더해 "어떤 이유로 거절됐다"를 확인한다. 응답 코드만 보면 엉뚱한 이유로 거절돼도 통과한다.
  - 오류 응답용 클래스와 전역 예외 처리 클래스는 Spring으로 API를 만들 때 흔히 쓰는 틀이다. 문제를 한 문장으로 적으면("없는 id인데 500이 나온다, 404로 답하고 싶다") 찾을 수 있다.
- 문제가 있었다면:
  - `handleValidationFailed`의 `@ExceptionHandler`를 `(.class)`로 비워 두었다 → 받을 예외의 이름이 빠진 것이다 → 리뷰에서 `MethodArgumentNotValidException`을 넣었다. 틀린 상태로는 실행하지 않았다 → 18개가 통과했다.
  - 소수 금액 테스트에도 `VALIDATION_FAILED`를 넣었다 → 소수 금액은 검증이 아니라 변환 단계에서 거절된다 → 리뷰에서 `MALFORMED_REQUEST`로 바꿨다. 틀린 상태로는 실행하지 않았다 → 바꾼 뒤 예상대로 이 테스트 하나만 실패했고, 처리 메서드를 넣은 뒤 통과했다.
  - `handleMalformedRequest`의 `@ExceptionHandler`에 `MethodArgumentNotValidException`을 적었다(매개변수는 `HttpMessageNotReadableException`) → 18 tests completed, 18 failed. 맨 위 테스트의 `Caused by` 맨 아래가 `IllegalStateException at ExceptionHandlerMethodResolver.java:148`이었고 그 위에 `BeanCreationException`이 있었다. 같은 예외를 받는 메서드가 둘이 되어 서버가 시작하지 못한 것으로 판단했다. 보고서의 문장은 읽지 않았다 → `HttpMessageNotReadableException`으로 고쳤다 → 18개가 통과했다.
- 알아 둘 것:
  - 오류 응답의 `message`는 세 가지 모두 고정 문구다. 예외 객체 `e`의 문장은 응답에 쓰지 않는다. `HttpMessageNotReadableException`의 문장에는 DTO의 클래스 이름 같은 내부 정보가 들어 있다.
  - `create_amountZero_returns400`의 JSON 줄 들여쓰기가 다른 테스트와 다르다. 보내는 내용은 같다.
  - 전부 실패하는 모양은 M2-4 구간 ④에서 설정값에 `;`를 붙였을 때와 같다. 그때는 설정, 이번에는 예외 처리 메서드가 원인이었다.
- 다음에 할 일: M2-5 구간 ③. 먼저 깨진 JSON(`{"title":`)과 없는 집행 구분(`"FOO"`)을 보내면 400과 `MALFORMED_REQUEST`라는 테스트 두 개를 쓴다. 처음부터 통과할 것으로 예상한다. 그다음 "그 밖의 예외 → 500과 `INTERNAL_ERROR`"로 간다.

## 2026-12-28 · M2-5 구간 ③ 그 밖의 예외는 500, 주소·방식 오류는 제 코드로
- 한 일:
  - 변환 단계에서 거절되는 경우 두 가지를 테스트로 더했다(`bb19adf`). `create_brokenJson_returns400`(본문 `{"title":`)과 `create_unknownCategory_returns400`(집행 구분 `"FOO"`)이다. 둘 다 400과 `MALFORMED_REQUEST`를 기대한다.
  - 같은 커밋에서, 스프링이 기본으로 답하던 두 경우를 테스트로 고정했다. `get_nonNumericId_returns400`(`GET /api/requests/abc`)과 `delete_isNotSupported_returns405`(`DELETE /api/requests/1`)다. 다음에 넣을 "모든 예외를 받는 메서드"가 이 둘을 바꾸는지 보려는 것이었다.
  - `get_withoutActorHeader_returns500WithoutDetails`를 먼저 쓰고 실패를 본 뒤, `GlobalExceptionHandler`에 `handleUnexpected`를 넣었다. `Exception`을 받아 500과 `INTERNAL_ERROR`, 고정 문구 `서버 오류가 발생했습니다`로 답한다.
  - 그 결과 깨진 두 테스트를 살리려고 메서드 둘을 더했다. `handleTypeMismatch`(`MethodArgumentTypeMismatchException` → 400, `MALFORMED_REQUEST`, `요청 형식이 올바르지 않습니다`)와 `handleMethodNotSupported`(`HttpRequestMethodNotSupportedException` → 405, `METHOD_NOT_ALLOWED`, `허용하지 않는 요청 방식입니다`)다.
  - 없는 주소 테스트 `unknownPath_returns404`를 쓰고 실패를 본 뒤 `handleNoResource`(`NoResourceFoundException` → 404, `NOT_FOUND`, `주소를 찾을 수 없습니다`)를 넣었다. 여기까지가 `5006d29`다.
  - `handleUnexpected`에 `log.error("처리하지 못한 예외", e)`를 넣었다(`fa3ac13`). 로거는 SLF4J의 `Logger`다.
  - 고치는 방법은 둘을 비교해 골랐다. 고른 것: 예외마다 처리 메서드를 더한다. 고르지 않은 것: 스프링의 `ResponseEntityExceptionHandler`를 상속한다. 이유: 새 개념 없이 지금까지 쓴 모양 그대로이고, 무엇을 어떤 코드로 답하는지 한 파일에 보인다. 빠뜨린 예외는 500과 고정 문구로 나가므로 정보가 새지 않는 쪽으로 틀린다.
  - `code`가 넷에서 여섯으로 늘었다. `METHOD_NOT_ALLOWED`와 `NOT_FOUND`를 더했다. `NOT_FOUND`는 주소 자체가 없는 경우이고 `REQUEST_NOT_FOUND`는 주소는 맞는데 그 번호의 요청이 없는 경우다.
- 확인한 것:
  - 깨진 JSON과 없는 집행 구분이 400이고 `code`가 `MALFORMED_REQUEST`다. 서버 코드를 바꾸지 않고 처음부터 통과했다.
  - `handleUnexpected`를 넣기 전: 23 tests completed, 1 failed. `get_withoutActorHeader_returns500WithoutDetails`가 `ServletException at ExpenditureRequestControllerTest.java:124`였고 `Caused by: java.lang.IllegalArgumentException`이 찍혔다.
  - `handleUnexpected`를 넣은 뒤: 23 tests completed, 2 failed. 새 테스트는 통과했고, 직전에 통과하던 `get_nonNumericId_returns400`(110번 줄)과 `delete_isNotSupported_returns405`(118번 줄)가 `AssertionError`로 실패했다.
  - 처리 메서드 둘을 더한 뒤: BUILD SUCCESSFUL(23개). 두 테스트에 `code` 확인 줄을 넣은 뒤에도 통과했다. 주소의 글자 id는 `MALFORMED_REQUEST`, 삭제 요청은 `METHOD_NOT_ALLOWED`다.
  - `unknownPath_returns404`를 넣은 직후: 24 tests completed, 1 failed (`AssertionError at ExpenditureRequestControllerTest.java:138`). `handleNoResource`를 넣은 뒤 BUILD SUCCESSFUL(24개). 없는 주소가 404이고 `code`가 `NOT_FOUND`다. 예외가 `NoResourceFoundException`이라는 예상이 이 통과로 확인됐다.
  - 헤더 없는 요청의 응답이 500, `INTERNAL_ERROR`, `message`가 정확히 `서버 오류가 발생했습니다`다. 예외의 문장(`X-Actor-Id 헤더가 없습니다`)은 응답에 나가지 않는다.
  - 로그를 넣기 전: `grep -c "헤더가 없습니다"`를 `ExpenditureRequestControllerTest`의 결과 파일(`build/test-results/test/TEST-...xml`)에 돌려 0이었다. 같은 파일에서 `grep -c "INFO"`는 18이었으므로 그 파일에 서버 로그가 들어 있다는 것도 확인했다.
  - 로그를 넣은 뒤: `grep -c "처리하지 못한 예외"`가 1이었다. 그 줄은 `ERROR ... i.g.d.sfas.error.GlobalExceptionHandler : 처리하지 못한 예외`였고 아래에 `java.lang.IllegalArgumentException: X-Actor-Id 헤더가 없습니다`가 찍혔다.
  - `5006d29` 전의 전체 `./gradlew test` 보고서가 51 tests, 0 failures였다(전날 45개 + 6개). `ExpenditureRequestControllerTest`는 24개다. `fa3ac13` 전의 전체 실행은 BUILD SUCCESSFUL이었다.
  - 커밋 셋의 줄 수: `bb19adf` 1 file changed, 47 insertions(+), 1 deletion(-). `5006d29` 2 files changed, 50 insertions(+), 3 deletions(-). `fa3ac13` 1 file changed, 4 insertions(+). 세 번 모두 커밋과 push 때 훅이 `Secret check passed.`를 출력했다.
  - 업무 규칙 R10(삭제 API가 없다)을 `DELETE /api/requests/1`이 405라는 테스트로 처음 확인했다.
- 확인하지 않은 것:
  - 실패했을 때 실제 응답 코드. `handleUnexpected`를 넣은 뒤 두 테스트와 없는 주소 테스트가 500으로 답했을 것으로 보지만, 터미널에는 `AssertionError`와 줄 번호만 찍혔고 보고서의 문장은 읽지 않았다.
  - 로그가 남는 것을 자동화 테스트로. `grep`으로 눈으로 보았다. `log.error` 줄을 지워도 테스트 24개는 통과한다.
  - 처리 메서드를 더하지 않은 스프링 표준 예외. 예를 들어 `Content-Type`이 JSON이 아닌 요청, 본문 없는 요청이 어떤 코드로 나가는지 보지 않았다. 지금은 500일 수 있다.
  - 임시 헤더의 나머지 두 경우(숫자가 아닌 값, 없는 사용자)의 응답. 헤더 없음 하나만 테스트했다.
  - `message`. 404 둘과 500만 `message`까지 확인하고 나머지는 `code`만 확인한다.
  - 보낸 쪽의 잘못(400, 404, 405)이 서버 로그에 남는지. 처리 메서드 여섯에는 로그를 넣지 않았다.
  - 실제 서버(Postman)에서의 응답. 모두 자동화 테스트로만 확인했다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 예외에는 조상이 있고 모든 예외의 조상이 `Exception`이다. `@ExceptionHandler(Exception.class)`는 어떤 예외든 받는다.
  - 스프링은 더 구체적인 쪽을 먼저 고른다. 그 예외를 정확히 지목한 메서드가 있으면 `Exception`을 받는 메서드보다 그쪽이 받는다.
  - 스프링은 예외가 나면 `@RestControllerAdvice`에 먼저 묻고, 받는 메서드가 없을 때만 기본 처리로 넘긴다. 그래서 모든 예외를 받는 메서드를 넣으면 기본 처리가 400·404·405로 답하던 것까지 500으로 바뀐다.
  - 동작을 바꾸기 전에 지금의 동작을 테스트로 고정해 둔다. 바꾼 뒤 무엇이 깨졌는지 그 테스트가 알려 준다. 고정해 두지 않은 것(없는 주소)은 따로 찔러 보기 전까지 깨진 줄 몰랐다.
  - 응답과 서버 로그는 읽는 사람이 다르다. 응답에는 고정 문구만, 서버 로그에는 예외 전체를 남긴다. 응답만 막고 로그를 남기지 않으면 500의 원인을 아무도 알 수 없다.
  - "0건"이라는 결과를 믿으려면 찾는 곳에 내용이 들어 있는지부터 확인한다. `INFO`가 18줄인 것을 보고 나서야 `헤더가 없습니다` 0줄에 의미가 생겼다.
  - 변환과 검증을 가르는 질문은 "자바 객체가 만들어지기는 했는가"다. `FOO`는 객체를 만드는 도중에 막히고, 금액 0원은 만들어진 뒤 규칙에 걸린다.
  - 긴 예외 이름은 외우는 것이 아니라 실패 기록에서 보고 옮겨 적는 것이다.
- 문제가 있었다면:
  - `handleUnexpected`를 넣자 직전까지 통과하던 테스트 둘이 실패했다(`get_nonNumericId_returns400`, `delete_isNotSupported_returns405`) → `Exception`을 받는 메서드가 생기면서, 스프링 기본 처리가 400과 405로 답하던 예외를 그 메서드가 먼저 받았다 → 두 예외를 정확히 지목하는 처리 메서드를 더했다 → 23개가 통과했고 `code`까지 확인한다.
  - 같은 원인으로 없는 주소도 404가 아니게 되어 있었다. 고정해 둔 테스트가 없어 드러나지 않았다 → `unknownPath_returns404`를 써서 실패를 확인했다 → `handleNoResource`를 더했다 → 24개가 통과했다.
  - 500의 원인이 서버 로그에 남지 않았다(`grep` 0줄) → 예전에는 받는 곳이 없어 스프링이 `ERROR`로 찍어 주었는데, 처리 메서드가 받아 응답만 만들고 끝냈다 → `log.error`를 넣었다 → `grep` 1줄, 예외의 종류와 문장이 찍혔다.
  - 변환 실패 테스트의 빈칸 셋을 채우지 못했다 → 힌트가 값을 직접 말하지 않았다 → 값을 그대로 받아 채웠다. 틀린 상태로는 실행하지 않았다.
  - 테스트 보고서에서 출력 탭을 찾지 못했다 → 결과 파일을 `grep`으로 보는 방법으로 바꿨다.
- 알아 둘 것:
  - `GlobalExceptionHandler`에 처리 메서드가 일곱 개다. 여기에 없는 스프링 표준 예외는 `handleUnexpected`로 가서 500이 된다. 보낸 쪽의 잘못이 서버 오류로 답해질 수 있다는 한계다. 내용은 숨겨진다.
  - `handleUnexpected`는 클래스의 맨 아래에 둔다. 순서가 동작을 바꾸지는 않지만 "나머지 전부"라는 뜻이 읽힌다.
  - 로그에는 비밀번호나 세션 값 같은 것을 찍지 않는다. 지금 찍는 것은 예외 하나뿐이다.
  - 주소의 글자 id는 본문 문제가 아니지만 `code`는 `MALFORMED_REQUEST`를 같이 쓴다. `message`만 다르다.
  - 테스트 파일에 빈 줄이 겹친 곳이 있고 import 구역의 빈 줄 하나가 없어졌다. `GlobalExceptionHandler`도 `package` 아래 빈 줄이 없다. 동작과 무관하고 M2를 마무리할 때 정리한다.
- 다음에 할 일: M2-5 구간 ④. local 프로필로 서버를 켜고, M2-4 구간 ③의 표(가-1 ~ 가-8f)를 Postman으로 다시 보내 응답 코드와 본문을 그때와 나란히 적는다. 첫 동작은 서버를 켜는 것이다.

## 2026-12-28 · M2-5 구간 ④ 실제 서버로 다시 보기, 처리된 예외의 로그
- 한 일:
  - local 프로필로 서버를 켜고(`./gradlew bootRun`), M2-4 구간 ③에서 보낸 잘못된 요청 13건을 Postman으로 같은 순서로 다시 보냈다. 코드는 바꾸지 않았다.
  - 서버 콘솔의 로그를 건별로 대조했다.
  - `application.yaml`의 공통 구역에 설정 둘을 넣었다(`72755f0`). `spring.mvc.log-resolved-exception: true`와 `spring.jpa.open-in-view: false`다.
  - 화면 캡처 셋(가-2, 가-4, 가-7의 고친 뒤)은 저장소 밖(`~/sfas-evidence`)에 두기로 했다.
- 확인한 것 (모두 Postman에서 직접 본 응답이다. 따로 적지 않으면 헤더는 `X-Actor-Id: 1`):

  | # | 호출 | 12-27 (고치기 전) | 12-28 (고친 뒤) |
  |---|---|---|---|
  | 가-1 | `POST /api/requests`, 금액 0 | 400 | 400, `VALIDATION_FAILED` |
  | 가-2 | `GET /api/requests/999999` | 500 | 404, `REQUEST_NOT_FOUND` |
  | 가-3 | `PUT /api/requests/999999`, 본문은 정상 | 500 | 404, `REQUEST_NOT_FOUND` |
  | 가-4 | `GET /api/requests/1`, 헤더 없음 | 500 | 500, `INTERNAL_ERROR` |
  | 가-5 | `GET /api/requests/1`, `X-Actor-Id: abc` | 500 | 500, `INTERNAL_ERROR` |
  | 가-6 | `POST /api/requests`, `X-Actor-Id: 999999` | 500, 저장 없음 | 500, `INTERNAL_ERROR`, 저장 없음 |
  | 가-7 | `POST`, 금액 `1500000.9` | 201, 금액 1500000으로 저장 | 400, `MALFORMED_REQUEST`, 저장 없음 |
  | 가-8a | `POST`, 집행 구분 `"FOO"` | 400 | 400, `MALFORMED_REQUEST` |
  | 가-8b | `POST`, 금액 `"abc"` | 400 | 400, `MALFORMED_REQUEST` |
  | 가-8c | `POST`, 금액 `"1500000"` | 201, 금액 1500000 | 201, 금액 1500000, 새 요청의 id는 4 |
  | 가-8d | `POST`, 끊긴 JSON (`{"title":`) | 400 | 400, `MALFORMED_REQUEST` |
  | 가-8e | `POST`, 본문 없음 | 400 | 400, `MALFORMED_REQUEST` |
  | 가-8f | `GET /api/requests/abc` | 400 | 400, `MALFORMED_REQUEST` |

  - 응답 코드가 바뀐 것은 세 건이다. 없는 id 둘(500 → 404)과 소수 금액(201 → 400).
  - 오류 12건의 본문은 모두 `code`와 `message` 두 칸뿐이다. 12-27에 있던 `timestamp`, `status`, `error`, `path`는 없다.
  - `message`는 `VALIDATION_FAILED`가 `입력값이 올바르지 않습니다`, `REQUEST_NOT_FOUND`가 `요청을 찾을 수 없습니다`(id 없음), `INTERNAL_ERROR`가 `서버 오류가 발생했습니다`였다. `MALFORMED_REQUEST`는 본문 문제(가-7, 8a, 8b, 8d, 8e)에서 `요청 본문을 읽을 수 없습니다`, 주소 문제(가-8f)에서 `요청 형식이 올바르지 않습니다`였다.
  - 500 세 건의 응답에 예외의 문장이 나가지 않았다. 서버 콘솔에는 세 건 모두 `ERROR ... GlobalExceptionHandler : 처리하지 못한 예외`와 함께 찍혔고 예외와 난 자리가 서로 달랐다. 가-4는 `IllegalArgumentException: X-Actor-Id 헤더가 없습니다`(`HeaderCurrentActorProvider.java:22`), 가-5는 `NumberFormatException: For input string: "abc"`(`HeaderCurrentActorProvider.java:24`), 가-6은 `IllegalArgumentException: 행위자를 찾을 수 없습니다: 999999`(`ExpenditureRequestService.java:24`)다. 콘솔의 `ERROR` 줄은 셋이었다.
  - 가-6은 콘솔에 사용자 조회 SQL 하나 뒤에 바로 `ERROR`가 찍혔고 `insert`가 없었다. 13건을 보내는 동안 콘솔의 `insert`는 가-8c의 하나뿐이었다. 가-6과 가-7에서 요청이 저장되지 않았다.
  - 설정을 넣기 전에는 400과 404 아홉 건이 콘솔에 아무 줄도 남기지 않았다. 가-1에는 줄이 없었고 가-2와 가-3에는 조회 SQL만 있었다. 12-27에는 가-1에 `WARN` 한 줄, 가-2에 `ERROR`가 찍혔었다.
  - `log-resolved-exception: true`를 넣고 서버를 다시 켠 뒤 가-1을 다시 보내니, 응답은 같은 400 `VALIDATION_FAILED`이고 콘솔에 `WARN ... ExceptionHandlerExceptionResolver : Resolved [org.springframework.web.bind.MethodArgumentNotValidException: ...]` 한 줄이 생겼다. 그 줄에 `on field 'amount': rejected value [0]`과 `1 이상이어야 합니다`가 들어 있었다.
  - `open-in-view: false`를 넣은 뒤 전체 `./gradlew test`가 BUILD SUCCESSFUL이었다. 서버 시작 로그에서 `spring.jpa.open-in-view is enabled by default` 경고가 사라졌다. `GET /api/requests/1`이 200이었다.
  - `POST /api/requests/1`이 405이고 `code`가 `METHOD_NOT_ALLOWED`, `message`가 `허용하지 않는 요청 방식입니다`였다. 방식을 바꾸지 않고 보낸 것인데, 405를 실제 서버에서 본 첫 확인이 됐다.
  - 커밋 전 `git --no-pager diff`에 `application.yaml`의 `+` 네 줄만 나왔다.
  - M2-4 구간 ④에서 남긴 "서버를 켜고 Postman으로 소수 금액을 다시 보내는 것"이 가-7로 닫혔다. M2-5 구간 ①②③에서 남긴 "실제 서버(Postman)에서의 응답"과 "400·404가 서버 로그에 남는지"도 닫혔다.
- 확인하지 않은 것:
  - 커밋과 push 때의 출력(줄 수, 훅의 `Secret check passed.`). 올라간 결과만 보았다.
  - 전체 테스트의 개수. 보고서를 열지 않았다. 테스트를 더하지 않았으므로 51개일 것으로 예상한다.
  - 설정을 넣은 뒤 404, 405, 변환 실패, 500이 콘솔에 어떻게 남는지. `WARN ... Resolved` 줄은 검증 실패(가-1) 하나에서만 보았다. 500은 `ERROR`와 `WARN`이 함께 찍혀 두 줄이 될 것으로 예상한다.
  - 없는 주소(`NOT_FOUND`)를 실제 서버에서. 자동화 테스트로만 확인했다.
  - 처리 메서드를 더하지 않은 스프링 표준 예외. 본문 없는 요청(가-8e)은 이미 있는 메서드가 받는 것을 보았지만, `Content-Type`이 JSON이 아닌 요청 등은 보내지 않았다.
  - `log-resolved-exception`과 `open-in-view`의 자동화 테스트. 두 설정을 지워도 테스트는 통과한다.
  - 화면 캡처 셋을 실제로 저장했는지.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 자동화 테스트(MockMvc)와 실제 서버는 다르게 동작하는 곳이 있으므로, 단계를 닫기 전에 실제 서버로 한 번 본다. 이번에는 13건 모두 테스트와 같았다.
  - 스프링은 처리 메서드가 받아 응답까지 만든 예외를 기본으로는 로그에 남기지 않는다. `spring.mvc.log-resolved-exception`은 "처리된 예외도 로그에 남겨라"는 스위치다.
  - 심각도로 나눈다. 보낸 쪽의 잘못(400, 404, 405)은 `WARN`, 서버가 예상하지 못한 예외(500)는 `ERROR`다.
  - 응답에 담지 않기로 한 정보(어느 칸이 어떤 값으로 어느 규칙에 걸렸는지)는 없어진 것이 아니라 서버 로그에 남는다.
  - 예외 로그에서 읽을 줄은 정해져 있다. `ERROR`·`WARN` 줄, 바로 아래의 예외 한 줄, 그리고 `at io.github.drugjangsu...`로 시작하는 줄이다. 나머지는 스프링과 톰캣 내부다.
  - `open-in-view`는 DB와의 연결을 응답을 다 만들 때까지 열어 두는 기능이다. 끄면 서비스의 트랜잭션이 끝날 때 DB 일도 끝난다.
  - `tee`는 출력을 화면과 파일에 함께 남기고, `grep -n`은 찾은 줄에 번호를 붙인다.
  - malformed는 "모양이 잘못된"이라는 뜻이다. `MALFORMED_REQUEST`는 서버가 읽을 수 없는 형태로 온 요청이다.
- 문제가 있었다면:
  - 예외를 직접 처리하게 된 뒤 400과 404가 서버 로그에서 사라져 있었다 → 스프링은 처리 메서드가 해결한 예외를 기본으로는 로그에 남기지 않는다 → `spring.mvc.log-resolved-exception: true`를 넣었다 → 같은 요청(가-1)에 `WARN` 한 줄이 생긴 것을 콘솔에서 보았다.
  - 정상 조회를 보내려다 방식을 `POST`로 둔 채 보냈다 → 405가 왔다. 서버는 맞게 답한 것이다 → `GET`으로 바꿔 200을 확인했다.
- 알아 둘 것:
  - `log-resolved-exception`으로 남는 `WARN` 줄에는 거절된 값이 그대로 들어간다. 지금은 금액과 제목 같은 값뿐이다. M4에서 비밀번호를 받는 요청이 생기면 그 값이 로그에 찍히는지 확인해야 한다.
  - 개발 DB의 요청 4번은 가-8c로 만든 가상 데이터다. 1번은 M2-3에서 다른 사람의 이름으로 고쳐 본 흔적이 남아 있다(제목 "다른 사람이 고친 제목").
  - 임시 헤더의 문제 셋은 Q-B에서 정한 대로 500이다. M4에서 임시 헤더가 없어지면 가-4와 가-5는 생길 수 없는 경우가 된다.
- 다음에 할 일: M2를 완료로 정할지 결정한다. 완료로 정하면 PLAN.md의 "현재 위치"와 "계획과 달라진 것", README의 현재 상태를 M2 기준으로 고친다. 그다음은 M3-1(전이 규칙을 엔티티에)이고, 시작 전에 프로젝트 문서 `preview-m2-5-m3.md`의 B9(Q-E ~ Q-I)를 읽는다.

## 2026-12-28 · M3-1 구간 ① 금지 전이 예외, DRAFT 수정을 엔티티 테스트로 고정

- 한 일:
  - M3을 시작하기 전에 셋을 정했다. Q-E: 금지 전이 예외의 이름은 `InvalidStateTransitionException`, 예외 안의 문장에는 지금 상태와 시도한 행위를 담고(서버 로그용), 응답의 `message`는 고정 문구로 한다(`code`는 `INVALID_STATE_TRANSITION` 제안, M3-2에서 쓴다). Q-I: 허용 6칸은 테스트 메서드 하나씩, 금지 19칸은 매개변수 테스트로 쓴다. 엔티티의 승인·반려 메서드는 PLAN 8.5대로 M3-1에서 넣는다(결재 결정 저장과 API는 M3-3 그대로).
  - `expenditure` 패키지에 `InvalidStateTransitionException`을 만들었다(`b33d3c7`). `RuntimeException`을 상속하고, 생성자가 지금 상태(`RequestStatus`)와 행위(글자)를 받아 "SUBMITTED 상태에서는 수정할 수 없습니다" 모양의 문장을 만든다. 아직 이 예외를 던지는 곳은 없다.
  - 테스트 클래스 `ExpenditureRequestTest`를 새로 만들고 `update_draft_changesContentAndStaysDraft` 하나를 썼다(`b33d3c7`). 스프링과 DB 없이 `new`로 요청을 만들어 `update`를 부른다.
  - 구간의 순서를 바꿨다. "제출된 요청은 수정할 수 없다"는 `SUBMITTED` 요청을 만들 제출 메서드가 있어야 테스트할 수 있으므로, 수정 금지 검사는 구간 ②로 넘기고 이번에는 지금 되는 동작(DRAFT 수정)을 테스트로 고정했다.
- 확인한 것:
  - 시작 전 `git status`가 `working tree clean`, `git pull`이 `Already up to date.`, 컨테이너 `mysql`과 `mysql-test`가 Running이었다.
  - `ExpenditureRequestTest`만 실행했을 때 `BUILD SUCCESSFUL in 1s`였고 실행 창에 스프링 로고가 나오지 않았다.
  - 확인 줄 셋을 대조했다. 수정 뒤 제목이 "모니터 구매", 금액이 300000, 상태가 `DRAFT`다.
  - 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였다.
  - 커밋 전 `git status`에 새 파일 둘만 나왔다. 커밋은 `2 files changed, 33 insertions(+)`, 훅의 `Secret check passed.`가 커밋과 push에서 한 번씩 나왔고, push는 `f11132a..b33d3c7`이었다.
- 확인하지 않은 것:
  - 금지된 전이의 차단. `update`는 아직 상태를 보지 않는다. 제출된 요청이나 종결된 요청도 수정된다.
  - 전체 테스트의 개수. 보고서를 열지 않았다. 하나를 더했으므로 52개일 것으로 예상한다.
  - 수정 뒤의 사유와 집행 구분. 확인 줄이 없다.
  - 예외의 문장이 기대한 모양으로 만들어지는지. 테스트가 없다.
  - 금액 확인 줄에 글자(`"300_000L"`)를 넣은 채로는 실행하지 않았다. 고친 뒤에만 실행했다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 테스트의 세 부분은 하는 일이 다르다. 준비는 대상을 만들고, 실행은 시키고, 확인은 대상에게 물어서 기대한 값과 비교한다. 실행 줄은 시킨 대로 되었는지 알려 주지 않는다.
  - 요청에는 내용(제목, 금액, 사유, 집행 구분)과 상태(진행 단계)가 따로 있다. 수정은 내용을 바꾸고 상태는 그대로 둔다(전이 표의 T2).
  - `new`로 만든 요청은 테스트가 도는 동안 메모리에만 있다. DB에 저장되지 않는다.
  - 규칙이 엔티티 안에 있으면 엔티티만으로 시험할 수 있다. 서버를 띄우는 테스트보다 훨씬 빨리 끝난다.
  - 따옴표로 감싸면 숫자가 아니라 글자다. `300_000L`의 `_`는 자릿수 구분, `L`은 `long` 표시다.
  - `RuntimeException`을 상속한 예외는 던지는 메서드에 `throws`를 적지 않아도 된다.
- 문제가 있었다면:
  - 금액 확인 줄에 `"300_000L"`을 따옴표째 적었다 → 숫자(`long`)와 글자를 비교하게 된다 → 따옴표를 지웠다 → 고친 뒤 테스트가 통과했다.
- 다음에 할 일: M3-1 구간 ②. `ExpenditureRequestTest`에 "DRAFT 요청을 제출하면 `SUBMITTED`가 되고 `submittedAt`이 채워진다"는 테스트를 먼저 쓰고(제출 메서드가 없어 컴파일되지 않는 것이 시작이다), 엔티티에 제출 메서드를 만든다.

## 2026-12-28 · M3-1 구간 ② 제출 전이, DRAFT가 아닌 요청의 수정 거절

- 한 일:
  - `ExpenditureRequestTest`에 제출 테스트 `submit_draft_becomesSubmittedAndRecordsSubmittedAt`을 먼저 썼다. `submit()`이 없어 빨간 줄(컴파일되지 않음)인 상태에서 시작했다.
  - `ExpenditureRequest`에 `submit()`을 만들었다(`44b8c6e`). `DRAFT`가 아니면 `InvalidStateTransitionException`을 던지고, `DRAFT`면 상태를 `SUBMITTED`로 바꾸고 `submittedAt`에 지금 시각을 넣는다. 구간 ①에서 만든 예외가 여기서 처음 쓰였다.
  - 테스트 `update_submitted_throwsAndKeepsContent`를 쓰고, 검사를 넣기 전에 실패하는 것을 먼저 보았다.
  - `update` 맨 앞의 M2-3 주석을 실제 검사로 바꿨다(`44b8c6e`). `DRAFT`가 아니면 같은 예외를 던진다. 값을 바꾸는 줄보다 위에 있다.
- 확인한 것:
  - `submit()`을 만든 뒤 `ExpenditureRequestTest` 2개가 `BUILD SUCCESSFUL in 1s`였다(15:38). 제출 전 `submittedAt`이 `null`, 제출 뒤 상태가 `SUBMITTED`, `submittedAt`이 `null`이 아니다.
  - 검사를 넣기 전: `3 tests completed, 1 failed`. 실패한 것은 `update_submitted_throwsAndKeepsContent`이고 메시지는 `Expecting code to raise a throwable.`이었다. 제출된 요청이 거절 없이 수정됐다는 뜻이다.
  - 검사를 넣은 뒤: 같은 테스트 클래스가 `BUILD SUCCESSFUL`이었다(15:42). 제출된 요청의 수정이 `InvalidStateTransitionException`으로 거절되고, 제목("노트북 구매")·금액(1500000)·상태(`SUBMITTED`)가 그대로다. `DRAFT` 수정 테스트도 그대로 통과했다.
  - 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였다(15:46).
  - 커밋 전 `git status`에 수정된 파일 둘만 나왔다. 커밋은 `2 files changed, 47 insertions(+), 1 deletion(-)`, 훅의 `Secret check passed.`가 두 번, push는 `2033180..44b8c6e`였다.
  - 전이 표 25칸 중 엔티티 테스트로 확인한 칸은 셋이다. `DRAFT` × 수정(허용), `DRAFT` × 제출(허용), `SUBMITTED` × 수정(금지).
- 확인하지 않은 것:
  - `submit()` 안의 거절. 이미 제출한 요청을 또 제출하면 막히는지 테스트가 없다.
  - 종결 상태(`APPROVED`, `REJECTED`, `CANCELED`)에서의 수정. 그 상태를 만들 메서드가 아직 없다. 필수 시나리오 7번(승인된 요청의 금액 수정)은 검증하지 않았다.
  - HTTP 응답. 이 예외를 409로 바꾸는 처리가 없다. 지금 API로 올라오면 500(`INTERNAL_ERROR`)일 것으로 예상하지만 보내 보지 않았다. 제출 API가 없어 실제 서버에서는 `SUBMITTED` 요청을 만들 수 없다.
  - `submittedAt`에 들어간 시각의 값. `null`이 아닌 것만 보았다.
  - 제출된 요청의 수정이 거절될 때 사유와 집행 구분이 그대로인지. 확인 줄이 없다.
  - 예외의 문장. 테스트가 없다.
  - 전체 테스트의 개수. 보고서를 열지 않았다. 54개일 것으로 예상한다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 테스트를 먼저 쓰면 "무엇이 있어야 하고 어떻게 동작해야 하는가"가 먼저 정해진다. 없는 메서드를 부르면 컴파일이 안 되고, 있는데 동작이 다르면 실행에서 실패한다.
  - 실패하는 것을 먼저 보아야 "검사를 넣어서 통과했다"고 말할 수 있다.
  - 전이 메서드는 검사가 먼저, 변경이 나중이다. 검사가 위에 있어야 거절할 때 아무것도 바뀌지 않는다.
  - 예외가 났는지와 함께 값이 그대로인지도 확인한다. 예외는 던졌는데 값은 이미 바꾼 경우를 잡기 위해서다.
  - `Expecting code to raise a throwable.`은 "예외가 날 줄 알았는데 나지 않았다"는 뜻이다.
- 알아 둘 것:
  - `update`와 `submit`의 검사가 같은 모양으로 두 번 있다. 취소·승인·반려까지 넣은 뒤 하나로 모을지 본다(선택적 리팩터링).
  - `ExpenditureRequestTest`의 준비(사용자와 요청을 만드는 세 줄)가 테스트마다 반복된다. 테스트가 더 늘면 도우미 메서드로 뺀다.
- 다음에 할 일: M3-1 구간 ③. `ExpenditureRequestTest`에 "DRAFT 요청을 취소하면 `CANCELED`가 되고 `submittedAt`은 비어 있다"는 테스트를 먼저 쓰고, 엔티티에 취소 메서드를 만든다. 취소는 `DRAFT`와 `SUBMITTED` 두 상태에서 된다(T4, T5).

## 2026-12-28 · M3-1 구간 ③ 취소 전이

- 한 일:
  - `ExpenditureRequestTest`에 취소 테스트 둘을 먼저 썼다. `cancel_draft_becomesCanceledAndSubmittedAtStaysEmpty`(T4)와 `cancel_submitted_becomesCanceledAndKeepsSubmittedAt`(T5)다. `cancel()`이 없어 빨간 줄인 상태에서 시작했다.
  - `ExpenditureRequest`에 `cancel()`을 만들었다(`65ec821`). `DRAFT`도 아니고 `SUBMITTED`도 아니면 `InvalidStateTransitionException`을 던지고, 아니면 상태를 `CANCELED`로 바꾼다. `submittedAt`은 건드리지 않는다.
- 확인한 것:
  - `ExpenditureRequestTest`가 `BUILD SUCCESSFUL in 932ms`였다(15:55).
  - `DRAFT`를 취소하면 상태가 `CANCELED`이고 `submittedAt`이 `null`이다.
  - 제출한 뒤 취소하면 상태가 `CANCELED`이고 `submittedAt`이 `null`이 아니다. 취소가 제출 시각을 지우지 않는다.
  - 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였다(15:55).
  - 커밋 전 `git status`에 수정된 파일 둘만 나왔다. 커밋은 `2 files changed, 38 insertions(+)`, 훅의 `Secret check passed.`가 두 번, push는 `984c0de..65ec821`이었다.
  - 전이 표 25칸 중 엔티티 테스트로 확인한 칸은 다섯이다. `DRAFT` × 수정·제출·취소(허용), `SUBMITTED` × 취소(허용), `SUBMITTED` × 수정(금지).
- 확인하지 않은 것:
  - `cancel()` 안의 거절. 종결된 요청을 취소하면 막히는지 테스트가 없다. `submit()` 안의 거절도 그대로 테스트가 없다.
  - 제출한 뒤 취소했을 때 `submittedAt`의 값이 제출 때의 시각과 같은지. `null`이 아닌 것만 보았다.
  - 취소 테스트를 먼저 실패시켜 보지 않았다. 메서드가 없어 컴파일되지 않는 것만 보았다.
  - HTTP 응답. 취소 API와 409 처리가 없다.
  - 전체 테스트의 개수. 보고서를 열지 않았다. 56개일 것으로 예상한다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 허용되는 상태가 둘이면 "A도 아니고 B도 아니면 거절"로 쓰고 `&&`로 잇는다. `||`로 쓰면 어떤 상태든 둘 중 하나는 아니므로 항상 거절한다.
  - 지우지 않는 것이 규칙이면 아무 줄도 쓰지 않는 것이 구현이다. 그 규칙은 코드가 아니라 테스트(`isNotNull()`)가 지킨다.
  - 상태만으로는 "쓰다가 버린 건"과 "제출했다가 회수한 건"을 구분할 수 없다. 둘 다 `CANCELED`다. 구분하는 것이 `submittedAt`이다.
- 다음에 할 일: M3-1 구간 ④. 엔티티에 승인·반려 메서드를 넣고(`SUBMITTED`에서만, T6·T7), 금지 칸을 매개변수 테스트로 확인한다. 첫 동작은 `ExpenditureRequestTest`에 "제출된 요청을 승인하면 `APPROVED`가 된다"는 테스트를 먼저 쓰는 것이다.

## 2026-12-28 · M3-1 구간 ④ 승인·반려 전이, 금지 전이 19칸의 엔티티 테스트

- 한 일:
  - `ExpenditureRequestTest`에 승인·반려 테스트 둘을 먼저 썼다. `approve_submitted_becomesApproved`(T6)와 `reject_submitted_becomesRejected`(T7)다.
  - `ExpenditureRequest`에 `approve()`와 `reject()`를 만들었다(`5182c29`). 둘 다 `SUBMITTED`가 아니면 `InvalidStateTransitionException`을 던지고, 상태만 `APPROVED`·`REJECTED`로 바꾼다. 반려 사유는 받지 않는다. 사유와 결재 결정 저장은 M3-3, 누가 승인할 수 있는지는 M5다.
  - 금지 칸을 매개변수 테스트(`@ParameterizedTest`, `@EnumSource`) 다섯 개로 썼다(`5182c29`). 행위 하나가 테스트 하나이고, `names`가 그 행위가 막혀야 하는 상태의 목록이다. 회차마다 "예외가 난다"와 "상태가 그대로다"를 확인한다.
  - 원하는 상태의 요청을 만드는 도우미 `requestIn(RequestStatus)`을 테스트 클래스에 두었다. 허용된 전이만 써서 그 상태까지 간다.
- 확인한 것:
  - 승인·반려 메서드를 만든 뒤 `ExpenditureRequestTest`가 `BUILD SUCCESSFUL`이었다(16:20).
  - 첫 매개변수 테스트(수정 금지)를 넣고 `BUILD SUCCESSFUL`이었다(16:22). import 두 줄에 빨간 줄이 없었다. 매개변수 테스트 라이브러리는 의존성을 더하지 않고도 쓸 수 있었다.
  - 다섯 개를 다 넣고 `BUILD SUCCESSFUL`이었다(16:30). 결과 파일(`build/test-results/test/TEST-...ExpenditureRequestTest.xml`)의 `<testcase` 수가 26이었다. `@Test` 일곱 개와 매개변수 테스트의 회차 19개(수정 4, 제출 4, 취소 3, 승인 4, 반려 4)다.
  - 결과 파일의 회차 이름이 기대한 목록과 같았다. `DRAFT, APPROVED, REJECTED, CANCELED` 묶음이 둘(승인, 반려), `APPROVED, REJECTED, CANCELED` 묶음이 하나(취소), `SUBMITTED, APPROVED, REJECTED, CANCELED` 묶음이 둘(수정, 제출)이다.
  - 전이 표 25칸을 모두 엔티티 테스트로 확인했다. 허용 6칸(T2~T7)은 다음 상태를, 금지 19칸은 예외와 상태가 그대로인 것을 확인한다.
  - 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였다(17:06).
  - 커밋 전 `git status`에 수정된 파일 둘만 나왔다. 커밋은 `2 files changed, 127 insertions(+)`, 훅의 `Secret check passed.`가 두 번, push는 `8a2457c..5182c29`였다.
- 확인하지 않은 것:
  - HTTP 응답. 제출·취소·승인·반려 API가 없고, 이 예외를 409로 바꾸는 처리도 없다. 필수 시나리오 7번(승인된 요청의 금액 수정 → 409)은 엔티티에서 막히는 것만 보았고 시나리오로는 세지 않는다.
  - 금지 칸에서 내용(제목, 금액, 사유, 집행 구분)이 그대로인지. 매개변수 테스트는 상태만 본다. 내용은 `SUBMITTED` × 수정 한 칸에서만 제목과 금액을 확인했다.
  - 거절될 때 `submittedAt`이 그대로인지.
  - 예외의 문장. 테스트가 없다.
  - 매개변수 테스트를 일부러 실패시켜 보지 않았다. `names`에 허용되는 상태를 넣었을 때 그 회차가 실패하는 모습은 보지 않았다.
  - 전체 테스트의 개수. 전체 보고서는 열지 않았다. 77개(51 + 26)일 것으로 예상한다.
  - 누가 할 수 있는가. 아무나 남의 요청을 제출·취소·승인·반려할 수 있다(M5).
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 매개변수 테스트는 다른 부분만 빈자리(매개변수)로 남긴 테스트 하나를, 값 목록의 값마다 한 번씩 돌린다. 테스트 메서드는 JUnit이 대신 부르므로, 빈자리에 넣을 값을 애너테이션으로 알려 준다.
  - `(RequestStatus status)`는 값을 받을 자리를 선언하는 것이다. 타입과 이름이고, 값은 부를 때 들어온다. class 타입이어도 같다.
  - `@EnumSource`의 `value`는 어느 enum인지, `names`는 그중 어느 값을 넣을지다. `names`는 "넣어라"는 목록이고, "막힌다"는 내용은 본문의 `assertThatThrownBy`에 있다.
  - enum은 값이 정해진 개수뿐이라 이름으로 지목할 수 있다. class는 `new`로 얼마든지 만들 수 있어 그렇게 할 수 없다.
  - `names`가 테스트마다 다른 것은 행위마다 막히는 상태가 다르기 때문이다. 상태 다섯에서 그 행위가 허용되는 상태를 빼면 `names`다.
  - `names`의 이름은 글자라서 틀려도 빨간 줄이 생기지 않는다. 없는 이름은 실행해야 드러나고, 빠뜨린 이름은 실행해도 드러나지 않는다. 그래서 돈 횟수를 결과 파일에서 세었다.
  - 따옴표 한 쌍이 이름 하나다. `"DRAFT", "APPROVED"`는 둘이고 `"DRAFT_APPROVED"`는 없는 이름 하나다.
- 문제가 있었다면:
  - `names`에 상태를 하나씩만 적거나(`"SUBMITTED"`, `"CANCELED"`) 두 이름을 하나로 붙여 적었다(`"DRAFT_APPROVED"`) → 안내의 힌트가 값을 그대로 적지 않고 "DRAFT로 시작"이라고만 했다 → 전이 표의 열에서 ❌ 칸을 그대로 옮겨 적었다 → 결과 파일의 `<testcase` 수가 26이고 회차 이름이 기대한 목록과 같은 것을 보았다.
- 알아 둘 것:
  - 다섯 메서드의 검사가 같은 모양으로 다섯 번 있다. 하나로 모을지는 정하지 않았다(선택적 리팩터링).
  - `ExpenditureRequestTest`의 `@Test` 일곱 개는 준비 세 줄을 각자 쓰고 있다. `requestIn`으로 바꿀 수 있다(선택적 리팩터링).
  - `SUBMITTED` × 수정은 `@Test`와 매개변수 테스트 양쪽에서 확인한다. `@Test` 쪽은 제목과 금액까지 본다.
- 다음에 할 일: M3-2(제출·취소 API). 첫 동작은 `ExpenditureRequestControllerTest`에 "`POST /api/requests/{id}/submit`을 보내면 200이고 상태가 `SUBMITTED`다"는 테스트를 먼저 쓰는 것이다. 이어서 금지 전이의 409(`code`는 `INVALID_STATE_TRANSITION` 제안, `GlobalExceptionHandler`에 메서드 하나)를 넣는다.

## 2026-12-31 · M3-2 구간 ① 제출 API

- 한 일:
  - `ExpenditureRequestControllerTest`에 `submit_draft_returns200AndSubmitted`를 먼저 쓰고, 주소가 없어 실패하는 것을 보았다.
  - 서비스에 `submit(actorId, requestId)`를 만들었다(`dcba386`). 요청을 찾고(없으면 `RequestNotFoundException`), 엔티티의 `submit()`을 부르고, 저장한 뒤 응답으로 옮긴다. 상태 검사는 서비스에 쓰지 않았다. 엔티티가 한다.
  - 컨트롤러에 `POST /api/requests/{id}/submit`을 만들었다(`dcba386`). 본문은 받지 않는다.
- 확인한 것:
  - 주소를 만들기 전: `Status expected:<200> but was:<404>`. 응답 본문은 `{"code":"NOT_FOUND","message":"주소를 찾을 수 없습니다"}`였다(21:52).
  - 주소를 만든 뒤: 같은 테스트가 `BUILD SUCCESSFUL in 3s`였다(21:53). 응답이 200이고 `status`가 `SUBMITTED`, `submittedAt`이 비어 있지 않다.
  - 그 실행의 로그에 `update expenditure_requests set ... status=?, submitted_at=? ...`가 있었다. 만들기 전의 실행에는 없었다.
  - 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였다(21:54).
  - 커밋 전 `git status`에 수정된 파일 셋만 나왔다. 커밋은 `3 files changed, 34 insertions(+)`, 훅의 `Secret check passed.`가 두 번, push는 `c548263..dcba386`이었다.
- 확인하지 않은 것:
  - 이미 제출한 요청을 API로 다시 제출하거나 수정할 때의 응답. 409 처리가 아직 없어 500(`INTERNAL_ERROR`)일 것으로 예상한다. 제출 API가 생겼으므로 이제 실제 서버에서도 생길 수 있는 경우다. M3-2 구간 ③에서 409로 바꾼다.
  - 없는 요청을 제출할 때의 404. 테스트가 없다.
  - 실제 서버(Postman)에서의 호출.
  - 전체 테스트의 개수. 보고서를 열지 않았다. 78개일 것으로 예상한다.
  - 누가 제출할 수 있는가. `actorId`를 받기만 하고 검사하지 않는다. 아무나 남의 요청을 제출할 수 있다(M5).
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 컨트롤러는 주소를 받아 넘기고, 서비스는 "꺼낸다 → 바꾼다 → 넣는다 → 답한다"를 하고, 엔티티는 바꿔도 되는지 판단한다. `submit`이라는 이름의 메서드가 셋이지만 맡은 일이 다르다.
  - 테스트의 주소는 글자라서 없는 주소를 적어도 빨간 줄이 생기지 않는다. 실행해야 드러난다.
  - 같은 404라도 `code`로 뜻을 구분한다. `NOT_FOUND`는 주소가 없는 것이고 `REQUEST_NOT_FOUND`는 그 번호의 요청이 없는 것이다.
- 다음에 할 일: M3-2 구간 ②(취소 API). 첫 동작은 `ExpenditureRequestControllerTest`에 "`POST /api/requests/{id}/cancel`을 보내면 200이고 상태가 `CANCELED`다"는 테스트를 먼저 쓰는 것이다.

## 2027-01-01 · M3-2 구간 ② 취소 API

- 한 일:
  - 제출 테스트를 복사해 네 곳(이름, 주소, 기대하는 상태, `submittedAt` 확인)을 바꿔 `cancel_draft_returns200AndCanceled`를 먼저 썼다. 주소가 없어 실패하는 것을 보았다.
  - 서비스에 `cancel(actorId, requestId)`, 컨트롤러에 `POST /api/requests/{id}/cancel`을 만들었다(`490e7b4`). 둘 다 `submit`을 복사해 만들었다. 서비스에서 다른 것은 메서드 이름과 `request.cancel()` 한 줄이다.
- 확인한 것:
  - 주소를 만들기 전: `Status expected:<200> but was:<404>`, 본문의 `code`는 `NOT_FOUND`였다(14:49).
  - 주소를 만든 뒤: 같은 테스트가 `BUILD SUCCESSFUL in 3s`였다(14:52). `DRAFT` 요청을 취소하면 200이고 `status`가 `CANCELED`, `submittedAt`이 비어 있다.
  - 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였다(14:52).
  - 커밋 전 `git status`에 수정된 파일 셋만 나왔다. 커밋은 `3 files changed, 35 insertions(+)`, 훅의 `Secret check passed.`가 두 번, push는 `8570a2f..490e7b4`였다.
- 확인하지 않은 것:
  - 제출한 요청을 API로 취소하는 경우(T5). 엔티티 테스트로만 확인했다.
  - 금지된 전이의 응답. 409 처리가 아직 없어 500일 것으로 예상한다(구간 ③).
  - 없는 요청을 취소할 때의 404. 테스트가 없다.
  - 실제 서버(Postman)에서의 호출.
  - 전체 테스트의 개수. 보고서를 열지 않았다. 79개일 것으로 예상한다.
  - 누가 취소할 수 있는가. 아무나 남의 요청을 취소할 수 있다(M5).
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 제출과 취소는 서비스에서 "꺼낸다 → 바꾼다 → 넣는다 → 답한다"가 같고 "바꾼다"만 다르다.
  - 복사한 코드에서 부르는 메서드 이름을 고치지 않으면 빨간 줄 없이 다른 일을 한다(취소를 불렀는데 제출이 된다). 상태를 확인하는 줄이 그것을 잡는다.
- 다음에 할 일: M3-2 구간 ③(금지 전이를 409로). 첫 동작은 `ExpenditureRequestControllerTest`에 "이미 제출한 요청을 다시 제출하면 409이고 `code`가 `INVALID_STATE_TRANSITION`이다"는 테스트를 쓰고, 지금 실제로 어떤 응답이 나오는지 보는 것이다.

## 2027-01-01 · M3-2 구간 ③ 금지된 상태 전이를 409로

- 한 일:
  - `ExpenditureRequestControllerTest`에 `submit_alreadySubmitted_returns409`를 먼저 쓰고, 지금 어떤 응답이 나오는지 보았다.
  - `GlobalExceptionHandler`에 `InvalidStateTransitionException`을 받는 메서드를 더했다(`e00318a`). 409이고 `code`는 `INVALID_STATE_TRANSITION`, `message`는 `현재 상태에서는 할 수 없는 작업입니다`(고정 문구)다. 이로써 Q-E의 `code` 이름이 확정됐고, 오류의 `code`는 일곱 개가 됐다.
- 확인한 것 (이미 제출한 요청에 `POST /api/requests/{id}/submit`):

  | | 고치기 전 (14:55) | 고친 뒤 (14:59) |
  |---|---|---|
  | 응답 | 500, `INTERNAL_ERROR`, `서버 오류가 발생했습니다` | 409, `INVALID_STATE_TRANSITION`, `현재 상태에서는 할 수 없는 작업입니다` |
  | 서버 로그 | `ERROR ... 처리하지 못한 예외`와 호출 경로 전체, `WARN ... Resolved` 한 줄 | `WARN ... Resolved` 한 줄 |

  - 두 번 모두 로그에 예외의 문장 `SUBMITTED 상태에서는 제출할 수 없습니다`가 있었다. 거절한 곳은 엔티티의 `submit`이다. 이 문장은 응답에 나가지 않았다.
  - 전체 테스트를 강제로 다시 돌렸다(`./gradlew test --rerun`). `BUILD SUCCESSFUL in 4s`였고(15:03), 결과 파일의 `<testcase` 수가 80이었다. 그동안 예상으로 적어 온 개수를 처음 세어 확인했다.
  - 커밋 전 `git status`에 수정된 파일 둘만 나왔다. 커밋은 `2 files changed, 25 insertions(+)`, 훅의 `Secret check passed.`가 두 번, push는 `67b7861..e00318a`였다.
- 확인하지 않은 것:
  - 나머지 금지된 전이의 409. 지금은 `SUBMITTED` × 제출 한 칸만 API로 확인했다. 나머지는 M3-4에서 한다.
  - 승인된 요청의 금액 수정이 409인지(필수 시나리오 7번). 승인 API가 아직 없다.
  - 제출한 요청을 API로 취소하는 경우(T5). 아래의 실수 때 200과 `CANCELED`, 남아 있는 `submittedAt`을 눈으로 보았지만 테스트로 남기지 않았다.
  - 실제 서버(Postman)에서의 호출.
  - 누가 할 수 있는가. 아무나 남의 요청을 제출·취소할 수 있다(M5).
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 400번대는 보낸 쪽의 잘못, 500번대는 서버 쪽의 잘못이라는 뜻이다. 규칙대로 거절한 것을 500으로 답하면, 보낸 쪽은 고장인 줄 알고 다시 보내고 운영하는 쪽은 진짜 고장을 로그에서 찾기 어렵다.
  - 예외를 받는 메서드가 여럿이면 스프링은 더 구체적으로 맞는 것을 고른다. 맞는 것이 없을 때만 `Exception`을 받는 메서드(500)로 간다. 메서드를 적은 순서와는 상관없다.
  - `./gradlew test`의 결과가 `4 up-to-date`이면 테스트를 다시 돌리지 않고 지난 성공 결과를 쓴 것이다. 꼭 다시 돌려야 하면 `--rerun`을 붙인다.
- 문제가 있었다면:
  - 처음 쓴 테스트가 기대(500)와 다르게 실패했다. 응답이 200이고 `No value at JSON path "$.code"`가 나왔다 → 제출 테스트 대신 취소 테스트를 복사해 주소가 `/cancel`이었고, 제출된 요청의 취소는 허용된 전이다 → 주소를 `/submit`으로, `isOk`를 `isConflict`로 고쳤다 → `Status expected:<409> but was:<500>`으로 기대한 실패를 보았다.
- 알아 둘 것:
  - `submit_alreadySubmitted_returns409`의 첫 주석이 "DRAFT 요청"으로 되어 있다. 이미 제출한 요청이 맞다. 다음에 이 파일을 고칠 때 바꾼다.
- 다음에 할 일: M3-3(승인·반려 API와 결재 결정 저장). 시작 전에 Q-F(승인에도 의견을 받을지), Q-G(반려 사유의 길이), Q-H(단건 조회에 결재 결과를 언제 붙일지)를 정한다.

## 2027-01-01 · M3-3 구간 ① 승인 API와 결재 결정 저장

- 한 일:
  - M3-3을 시작하기 전에 셋을 추천안대로 정했다. Q-F: 승인에도 의견을 받되 쓰지 않아도 된다(반려는 사유 필수). Q-G: 의견과 사유는 최대 500자(`comment` 컬럼의 길이). Q-H: 단건 조회에 결재 결과를 붙이는 것은 M3-3의 마지막 구간에서 한다.
  - `approval` 패키지에 `ApprovalControllerTest`를 새로 만들고 `approve_submitted_returns200AndSavesDecision`을 먼저 썼다.
  - `ApprovalService.approve(actorId, requestId)`와 `ApprovalController`의 `POST /api/requests/{id}/approve`를 만들었다(`7755e71`). 결정하는 사람과 요청을 찾고, 엔티티의 `approve()`를 부르고, `approval_decisions`에 한 줄을 저장하고, 요청을 저장한다. 메서드 전체가 `@Transactional` 하나 안에 있다. 의견은 아직 받지 않는다(`null`).
- 확인한 것:
  - 주소를 만들기 전: `Status expected:<200> but was:<404>`, 본문의 `code`는 `NOT_FOUND`였다(15:07).
  - 만든 뒤: 같은 테스트가 `BUILD SUCCESSFUL in 3s`였다(15:10). 응답이 200이고 `status`가 `APPROVED`다. 결재 결정이 1건이고, 결정한 사람이 승인자이며, 결정이 `APPROVED`다.
  - 그 실행의 로그에 `insert into approval_decisions`와 `update expenditure_requests`가 차례로 있었다.
  - 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 5s`였다(15:43).
  - 커밋 전 `git status`에 새 파일 셋만 나왔다. 커밋은 `3 files changed, 138 insertions(+)`, 훅의 `Secret check passed.`가 두 번, push는 `95a0af2..7755e71`이었다.
- 확인하지 않은 것:
  - 둘 중 하나가 실패하면 함께 되돌아가는지(필수 시나리오 10번). 한 트랜잭션에 넣기만 했고 실패시켜 보지 않았다. M6에서 확인한다.
  - 제출하지 않은 요청이나 이미 승인된 요청을 승인할 때의 409. M3-4에서 한다.
  - 없는 요청을 승인할 때의 404, 없는 행위자가 승인할 때의 응답(500 예상).
  - 결재 결정의 단계(`step`), 대상 요청, 결정 시각. 이 테스트에서는 사람과 결정만 보았다.
  - 누가 승인할 수 있는가. 테스트의 승인자에게 APPROVER 역할을 주지 않았는데도 승인됐다. 요청자가 자기 요청을 승인하는 것도 막지 않는다(M5).
  - 동시에 두 번 승인하는 경우(M7).
  - 전체 테스트의 개수. 이번에는 세지 않았다. 81개일 것으로 예상한다.
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 승인은 두 곳에 적는다. 요청의 상태만 바꾸면 "승인됐다"는 알 수 있어도 "누가 승인했는지"는 알 수 없다.
  - `@Transactional`은 메서드 안의 DB 작업을 한 묶음으로 만든다. 중간에 실패하면 모두 되돌린다. 차변과 대변이 함께 기록되거나 함께 취소되는 것과 같다.
- 다음에 할 일: M3-3 구간 ②(반려 API). 첫 동작은 `ApprovalControllerTest`에 "사유를 적어 반려하면 200이고 상태가 `REJECTED`이며 결재 결정에 사유가 남는다"는 테스트를 먼저 쓰는 것이다.

## 2027-01-01 · M3-3 구간 ② 반려 API와 사유 필수, 승인의 선택 의견

- 한 일:
  - 반려 API `POST /api/requests/{id}/reject`를 만들었다(`771bc37`). 본문의 `comment`를 사유로 받아 `approval_decisions`에 저장한다. 서비스의 `reject`는 `approve`를 복사해 네 곳을 바꿨다.
  - 반려 사유를 필수로 했다(`771bc37`). `RejectRequest`의 `comment`에 `@NotBlank`와 `@Size(max = 500)`을, 컨트롤러의 본문에 `@Valid`를 붙였다.
  - 승인할 때도 의견을 받도록 했다(`a098a4a`). `ApproveRequest`의 `comment`에는 `@Size(max = 500)`만 있다. 본문 자체가 없어도 된다(`@RequestBody(required = false)`).
  - 세 가지 모두 테스트를 먼저 쓰고 실패하는 것을 본 뒤에 고쳤다.
- 확인한 것 (모두 `ApprovalControllerTest`):

  | 테스트 | 고치기 전 | 고친 뒤 |
  |---|---|---|
  | `reject_withReason_returns200AndSavesDecision` | 404 (15:57) | 200, `REJECTED`. 결재 결정 1건에 결정한 사람, `REJECTED`, 사유가 남는다 (17:24) |
  | `reject_blankReason_returns400AndSavesNothing` | 200, `REJECTED` (17:52) | 400, `VALIDATION_FAILED`. 결재 결정 0건, 상태는 `SUBMITTED` 그대로 (18:14) |
  | `approve_withComment_returns200AndSavesComment` | 응답은 200인데 저장된 의견이 `null` (18:20) | 200이고 의견이 저장된다 (18:24) |

  - 공백 사유를 막은 뒤의 로그에는 그 테스트의 `insert into approval_decisions`와 `update expenditure_requests`가 없었다. 막기 전에는 둘 다 있었다.
  - 본문 없이 승인하는 기존 테스트(`approve_submitted_returns200AndSavesDecision`)도 그대로 통과했다. 네 테스트가 `BUILD SUCCESSFUL in 2s`였다(18:24).
  - 커밋은 `771bc37`(반려, 파일 4개)과 `a098a4a`(승인 의견, 파일 4개)다. GitHub에서 확인했다.
- 확인하지 않은 것:
  - 두 커밋 전에 돌린 전체 `./gradlew test`와 `git status`의 출력. 직접 보지 않았다. 구간 ③에서 전체를 다시 돌려 개수까지 센다(84개 예상).
  - 사유가 500자일 때와 501자일 때. 사유 칸이 아예 없거나(`{}`) 본문이 없는 반려.
  - 승인 의견이 500자를 넘을 때.
  - 제출하지 않은 요청이나 종결된 요청을 반려할 때의 409(M3-4).
  - 상태 변경과 결재 결정이 함께 되돌아가는지(필수 시나리오 10번, M6).
  - 누가 반려할 수 있는가(M5).
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 값이 들어오는 길이 둘이다. `@PathVariable`은 주소에서, `@RequestBody`는 본문(JSON)에서 꺼낸다.
  - 입력 규칙은 두 곳이 짝이다. 받는 양식(record)에 규칙을 적고, 컨트롤러의 `@Valid`가 그 규칙을 검사하게 한다. `@Valid`를 빠뜨리면 빨간 줄 없이 규칙이 무시된다.
  - 컨트롤러에서 거절된 요청은 서비스까지 가지 않으므로 DB를 건드리지 않는다.
  - 응답이 200이어도 일이 제대로 됐다는 뜻은 아니다. 저장된 값까지 확인해야 조용히 버려진 값이 드러난다.
  - 메서드가 돌려주기로 한 타입이 있으면 `return`이 있어야 한다.
  - `조건 ? 맞을 때 값 : 아닐 때 값`은 `if`/`else`를 한 줄로 쓴 것이다.
- 문제가 있었다면:
  - 승인 의견을 받도록 고쳤는데도 저장된 의견이 `null`이었다(18:23, 4개 중 1개 실패) → 서비스의 `approve`가 의견을 매개변수로 받기만 하고, 결재 결정을 만들 때는 여전히 `null`을 넣고 있었다. 컴파일 오류가 아니고 응답도 200이라 테스트의 확인 줄에서만 드러났다 → `null`을 `comment`로 바꿨다 → 네 테스트가 모두 통과했다(18:24).
  - 컨트롤러의 `reject`에 `return`이 빠져 빨간 줄이 떴다 → `return`을 넣었다 → 통과했다(17:24).
- 다음에 할 일: M3-3 구간 ③(단건 조회에 결재 결과 붙이기, Q-H). 첫 동작은 `ExpenditureRequestControllerTest`에 "반려된 요청을 조회하면 결정과 사유가 함께 나온다"는 테스트를 먼저 쓰는 것이다.

## 2027-01-01 · M3-3 구간 ③ 단건 조회에 결재 결과 붙이기

- 한 일:
  - `GET /api/requests/{id}`의 응답에 결재 결과 목록 `decisions`를 붙였다(`24aca71`). 한 줄에 단계, 결정, 결정한 사람의 id, 의견, 결정 시각이 들어간다.
  - 단건 조회 전용 응답 `ExpenditureDetailResponse`와 결재 결과의 응답 `DecisionResponse`를 새로 만들었다. 목록과 제출·취소·승인·반려의 응답(`ExpenditureResponse`)은 바꾸지 않았다.
  - `ApprovalDecisionRepository`에 `findByRequestIdOrderByIdAsc`를 더하고, `ExpenditureRequestService`가 이 저장소를 쓰게 했다. 서비스를 직접 만드는 기존 테스트(`ExpenditureRequestServiceTest`)의 생성 부분 일곱 곳과 타입 두 곳을 맞춰 고쳤다.
  - `get_returns200AndRequest`에 "결재 전인 요청의 `decisions`는 비어 있다"는 확인 줄을 더했다. `submit_alreadySubmitted_returns409`의 틀린 주석을 고쳤다.
- 결정과 이유:
  - 결재 결과를 한 건이 아니라 목록으로 둔다. 결재 전은 빈 목록으로 나타내고, M9에서 검토 단계가 늘어도 응답 모양을 바꾸지 않는다.
- 확인한 것:
  - 고치기 전: 반려된 요청을 조회하면 200이고 `status`가 `REJECTED`인데 `decisions` 칸이 없었다. `No value at JSON path "$.decisions.length()"`로 실패했다(18:32).
  - 고친 뒤: 승인자가 사유를 적어 반려하고 요청자가 조회하면 `decisions`가 1건이고, 결정이 `REJECTED`, 결정한 사람이 승인자, 의견이 적은 사유와 같다(`reject_thenGet_showsDecisionToRequester`).
  - 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였고 결과 파일의 `<testcase` 수가 85였다(18:38). 구간 ②에서 보지 못한 전체 결과도 이것으로 확인했다.
  - 확인 줄과 주석을 고친 뒤 전체를 다시 돌려 `BUILD SUCCESSFUL in 4s`였다(18:40). 커밋 전 `git status`에 수정된 파일 여섯과 새 파일 둘만 나왔다.
- 확인하지 않은 것:
  - 승인된 요청을 조회했을 때의 `decisions`. 반려로만 확인했다.
  - 응답의 단계(`step`)와 결정 시각(`decidedAt`)의 값.
  - 실제 서버(Postman)에서의 승인, 반려, 조회.
  - 누가 볼 수 있는가. 아무나 남의 요청과 결재 사유를 조회할 수 있다(M5).
  - 금지된 승인·반려의 409(M3-4), 승인과 결재 기록의 롤백(M6).
  - 필수 보안 테스트 시나리오 10개. 하나도 검증하지 않았다.
- 배운 것:
  - 저장소의 메서드는 이름만 규칙대로 지으면 스프링이 SQL을 만든다. `findByRequestIdOrderByIdAsc`는 "이 요청 번호의 기록을 id 순서로"다.
  - 서비스가 쓰는 부품이 늘면 생성자가 바뀌고, 그 서비스를 `new`로 직접 만드는 테스트도 함께 바뀌어야 한다.
  - 테스트는 서로 독립이다. 다른 테스트 메서드에서 만든 사람과 요청은 쓸 수 없고, 메서드마다 준비를 새로 한다.
- 알아 둘 것:
  - `expenditure`와 `approval` 패키지가 이제 서로를 가져다 쓴다. 동작에는 문제가 없다. 더 얽히면 나누는 방법을 생각한다.
- 다음에 할 일: M3-4(금지된 전이가 모두 409인지 API로 확인). 첫 동작은 "이미 승인된 요청의 금액을 수정하면 409이고 금액이 그대로다"는 테스트를 `ExpenditureRequestControllerTest`에 쓰는 것이다.

## 2027-01-01 · M3-4 구간 ① 승인된 요청의 금액 수정이 409인지 API로 확인

- 한 일:
  - 승인까지 끝난 요청의 금액을 `PUT /api/requests/{id}`로 바꾸려 하면 409이고 금액과 상태가 그대로인지 확인하는 테스트를 더했다(`8181091`, `update_approved_returns409AndKeepsAmount`). 기능 코드는 바꾸지 않았다. 규칙(M3-1)과 409 처리(M3-2)는 이미 있었다.
- 확인한 것:
  - 처음부터 통과했다. `./gradlew test --tests "*ExpenditureRequestControllerTest"`가 `BUILD SUCCESSFUL in 3s`였다(18:55).
  - 테스트가 잘못된 코드를 잡는지 보려고 엔티티 `update`의 상태 검사를 맨 앞에서 맨 뒤로 잠시 옮겼다. 금액을 먼저 바꾸고 나서 거절하는 코드다. `28 tests completed, 1 failed`였고, 실패한 것은 이 테스트 하나, 위치는 금액 확인 줄(`ExpenditureRequestControllerTest.java:515`)이었다(18:57). 그 앞의 409와 `code` 확인 줄은 통과했다.
  - `git restore`로 엔티티를 되돌린 뒤 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였고 결과 파일의 `<testcase` 수가 86이었다(18:57).
- 확인하지 않은 것:
  - DB에 남은 금액. 테스트에 `@Transactional`이 붙어 있어 `saved`는 서비스가 다룬 것과 같은 객체다. 메모리의 값을 본 것이고 DB에서 다시 읽은 값이 아니다.
  - 나머지 금지 칸의 409. API로 확인한 것은 `SUBMITTED` × 제출, `APPROVED` × 수정 두 칸이다. 수정·제출·취소의 나머지는 구간 ②, 승인·반려는 구간 ③에서 한다.
  - 필수 보안 테스트 시나리오 7번은 규칙만 확인했다. 로그인과 인가가 없는 상태라 검증한 것으로 세지 않는다. 지금까지 0 / 10이다.
- 배운 것:
  - 응답이 409라고 해서 값이 그대로라는 뜻은 아니다. 거절하기 전에 값을 바꾸는 코드도 409로 답한다. 그래서 응답과 값을 둘 다 확인한다.
  - 처음부터 통과한 테스트는 코드를 일부러 망가뜨려 실패하는지 보아야 믿을 수 있다.
  - 상태 검사는 값을 바꾸기 전에 해야 한다.
- 다음에 할 일: M3-4 구간 ②(수정·제출·취소의 금지 11칸을 매개변수 테스트로). 첫 동작은 `ExpenditureRequestControllerTest`에 원하는 상태의 요청을 DB에 넣는 도우미 메서드를 쓰는 것이다.

## 2027-01-01 · M3-4 구간 ② 수정·제출·취소의 금지 11칸이 409인지 API로 확인

- 한 일:
  - 전이 표에서 수정·제출·취소가 막혀야 하는 11칸을 매개변수 테스트 세 개로 확인했다(`0d1a0ad`). 기능 코드는 바꾸지 않았다.
  - 원하는 상태의 요청을 만들어 DB에 넣는 도우미 `savedRequestIn`을 더했다. 허용된 전이만 써서 그 상태까지 간다.
  - 코드 서식 정리로 같은 파일의 기존 테스트 들여쓰기도 바뀌었다. 공백을 빼고 비교하면 지워진 줄이 없다(`git show -w`).
- 확인한 것 (모두 `ExpenditureRequestControllerTest`):

  | 테스트 | 막힌 상태 | 확인 |
  |---|---|---|
  | `update_notDraft_returns409AndKeepsRequest` | `SUBMITTED`, `APPROVED`, `REJECTED`, `CANCELED` | 409, `INVALID_STATE_TRANSITION`, 금액과 상태가 그대로 |
  | `submit_notDraft_returns409AndKeepsStatus` | `SUBMITTED`, `APPROVED`, `REJECTED`, `CANCELED` | 409, `INVALID_STATE_TRANSITION`, 상태가 그대로 |
  | `cancel_closed_returns409AndKeepsStatus` | `APPROVED`, `REJECTED`, `CANCELED` | 409, `INVALID_STATE_TRANSITION`, 상태가 그대로 |

  - 결과 파일에서 회차 11개의 이름이 위 목록과 같은 것을 보았다(19:13).
  - 취소의 목록에 허용되는 상태인 `SUBMITTED`를 일부러 넣었다. `40 tests completed, 1 failed`였고 실패한 것은 `[1] status = SUBMITTED` 회차 하나, 위치는 409 확인 줄(`ExpenditureRequestControllerTest.java:564`)이었다(19:14). M3-1에서 보지 않았던 매개변수 테스트의 실패를 이번에 보았다.
  - 목록을 되돌린 뒤 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였고 결과 파일의 `<testcase` 수가 97이었다(19:15).
- 확인하지 않은 것:
  - 승인·반려의 금지 8칸(구간 ③).
  - DB에 남은 값. 구간 ①과 같이 메모리에 있는 객체의 값을 보았다.
  - 누가 할 수 있는가(M5). 필수 보안 테스트 시나리오는 0 / 10이다.
- 배운 것:
  - `names`는 차례로 거쳐 가는 순서가 아니라 따로따로 돌릴 목록이다. 회차마다 새 요청을 만들고, 한 회차의 결과는 다른 회차에 영향을 주지 않는다.
  - 테스트의 실패는 "기대와 실제가 다르다"는 뜻이다. 서버가 틀렸을 수도 있고 기대가 틀렸을 수도 있다. 이번에는 기대를 일부러 틀리게 적었고 서버는 옳았다.
  - 커밋하지 않은 새 코드가 있는 파일에 `git restore`를 쓰면 그 코드까지 사라진다.
  - 붙여 넣은 코드의 들여쓰기가 밀리면 근처에 문법 오류가 있는지 먼저 본다.
- 다음에 할 일: M3-4 구간 ③(승인·반려의 금지 8칸). 첫 동작은 `ApprovalControllerTest`에 `savedRequestIn`과 승인의 매개변수 테스트를 쓰는 것이다. 409와 함께 결재 결정이 저장되지 않았는지도 확인한다.

## 2027-01-01 · M3-4 구간 ③ 승인·반려의 금지 8칸이 409인지 API로 확인

- 한 일:
  - 전이 표에서 승인·반려가 막혀야 하는 8칸을 매개변수 테스트 두 개로 확인했다(`9ffed1a`). 기능 코드는 바꾸지 않았다.
  - `ApprovalControllerTest`에도 도우미 `savedRequestIn`을 두었다. 엔티티의 상태만 바꾸고 결재 결정은 저장하지 않는다. 그래서 이미 승인·반려된 요청도 결재 결정은 0건에서 시작한다.
- 확인한 것 (모두 `ApprovalControllerTest`):

  | 테스트 | 막힌 상태 | 확인 |
  |---|---|---|
  | `approve_notSubmitted_returns409AndSavesNothing` | `DRAFT`, `APPROVED`, `REJECTED`, `CANCELED` | 409, `INVALID_STATE_TRANSITION`, 결재 결정 0건, 상태가 그대로 |
  | `reject_notSubmitted_returns409AndSavesNothing` | `DRAFT`, `APPROVED`, `REJECTED`, `CANCELED` | 위와 같음 |

  - 결과 파일에서 회차 8개의 이름이 위 목록과 같은 것을 보았다(19:21).
  - 서비스 `approve`의 순서를 잠시 바꿔 결재 결정을 먼저 저장하고 나서 상태를 검사하게 했다. `13 tests completed, 4 failed`였고 실패한 것은 승인 테스트의 네 회차, 위치는 모두 결재 결정이 비어 있는지 보는 줄(`ApprovalControllerTest.java:203`)이었다(19:23). 그 앞의 409와 `code` 확인 줄은 통과했다. 반려 쪽은 같은 확인 줄이라 실패시켜 보지 않았다.
  - `git restore`로 서비스를 되돌린 뒤 전체 `./gradlew test`가 `BUILD SUCCESSFUL in 4s`였고(19:25) 결과 파일의 `<testcase` 수가 105였다.
  - 구간 ②의 11칸과 합쳐 금지 19칸을 모두 API에서 409로 확인했다. M3-4를 마쳤다.
- 확인하지 않은 것:
  - 예외가 났을 때 이미 저장한 결재 결정이 DB에서 함께 취소되는지. 테스트에 `@Transactional`이 붙어 있어 이 테스트로는 볼 수 없다. 이번에 확인한 것은 "결재 결정을 저장하기 전에 거절한다"까지다(필수 시나리오 10번, M6).
  - 같은 요청에 승인이 동시에 두 번 들어올 때(필수 시나리오 8번, M7).
  - 누가 승인·반려할 수 있는가(M5). 필수 보안 테스트 시나리오는 0 / 10이다.
- 배운 것:
  - 순서가 틀린 코드도 409로 답한다. 응답만 보면 차이가 없고, 결재 결정이 남았는지 보아야 드러난다.
  - 일부러 실패시키는 확인은 테스트마다 하지 않는다. 새로운 종류의 확인 줄을 처음 쓸 때 한 번 한다.
  - Gradle 출력의 `4 up-to-date`는 바뀐 것이 없어 테스트를 다시 돌리지 않았다는 뜻이다. 코드를 고쳤다고 생각했는데 이 말이 나오면 고친 내용이 들어갔는지 먼저 본다.
  - 사유 없는 반려는 상태를 보기 전에 400으로 거절된다. 그래서 반려의 409를 확인하려면 사유를 적어 보내야 한다.
- 다음에 할 일: M3-5(인가 전 상태를 Postman으로 확인해 기록). 첫 동작은 로컬 서버를 켜고 requester1로 새 요청을 만든 뒤, `X-Actor-Id`를 requester2의 id로 바꿔 그 요청을 제출해 보는 것이다.

## 2027-01-01 · M3-5 인가 전 상태를 Postman으로 확인

- 한 일:
  - local 프로필로 서버를 켜고, 하면 안 되는 사람이 제출·승인을 할 수 있는지 Postman으로 확인했다. 코드는 바꾸지 않았다.
  - 시드 계정의 id와 역할을 DB에서 조회해 맞췄다. 1 `requester1`, 2 `requester2`(둘 다 REQUESTER), 3 `approver1`(APPROVER), 4 `dual1`(REQUESTER, APPROVER), 5 `auditor1`(AUDITOR).
- 확인한 것:

  | # | 요청 (쓴 사람) | 보낸 사람 (`X-Actor-Id`) | 행위 | 응답 | 막는 단계 |
  |---|---|---|---|---|---|
  | 1 | 5번 (1) | 2. 작성자가 아님 | 제출 | 200, `SUBMITTED` (19:36) | M5-2 |
  | 2 | 5번 (1) | 2. APPROVER 역할이 없음 | 승인 | 200, `APPROVED` (19:40) | M5-1 |
  | 3 | 6번 (4) | 4. 작성자 본인이면서 승인자 | 승인 | 200, `APPROVED` (19:41) | M5-4 |
  | 4 | 7번 (1), `DRAFT` | 3. 승인자 | 승인 | 409, `INVALID_STATE_TRANSITION` (19:43) | 상태 규칙(M3-1)이 이미 막음 |

  - 지금 서버는 "어떤 상태에서"만 검사하고 "누가"는 검사하지 않는다. 1~3은 모두 막히지 않았고, 4는 승인자가 보냈는데도 상태 때문에 막혔다.
  - DB 조회: 5번의 결재 결정은 `decider_id` 2, 6번은 `decider_id` 4로 남았다. 6번은 쓴 사람과 결정한 사람이 같다. 7번은 `DRAFT` 그대로이고 결재 결정이 없다.
  - 감사 로그는 0건이다. 승인한 사람은 결재 결정에 남지만, 5번을 제출한 사람이 2번이라는 사실은 DB 어디에도 남지 않았다.
  - 서버 로그를 보면 승인할 때 결정하는 사람의 역할(`user_roles`)까지 읽어 온다. 읽기만 하고 검사하지 않는다.
- 확인하지 않은 것:
  - 남의 요청을 취소하는 것, 승인자가 아닌 사람이 반려하는 것. 코드에 같은 검사가 없으므로 막히지 않을 것으로 예상한다.
  - 감사자(5번)가 요청을 만들거나 수정하는 것.
  - 로그인한 상태에서 남의 요청에 접근하는 것. 로그인이 생기는 M4 뒤에 확인한다.
  - 필수 보안 테스트 시나리오는 0 / 10이다. 이번 기록은 막기 전의 모습이다.
- 배운 것:
  - 상태 규칙과 권한은 다른 검사다. 상태 규칙이 모두 맞아도 권한이 비어 있으면 혼자서 남의 요청을 제출하고 승인까지 끝낼 수 있다.
  - 역할만 검사해서는 3번을 막지 못한다. `dual1`은 승인자가 맞기 때문이다. 작성자와 승인자가 같은지를 따로 검사해야 한다.
  - 막히는 것을 확인할 때는 막힌 이유가 하나만 남게 조건을 맞춘다. 4번을 처음에는 요청자(1)로 보냈다. 그러면 역할 때문인지 상태 때문인지 헷갈리므로 승인자(3)로 다시 보냈다.
- 다음에 할 일: M3을 완료로 정할지 판단한다. 정한 뒤의 첫 동작은 M4 전에만 찍을 수 있는 화면(임시 헤더로 남의 요청 조회·수정)을 남기는 것이다.

## 2027-01-01 · M4 전 확인: 임시 헤더로 남인 척하기

- 한 일:
  - M3을 완료로 정하고 PLAN v0.9와 README에 반영했다(`43c64af`).
  - M4에서 `X-Actor-Id`가 없어지면 다시 볼 수 없는 모습을 Postman으로 확인하고 캡처로 남겼다. 코드는 바꾸지 않았다.
- 확인한 것 (요청 8번은 `requester1`이 금액 1,500,000원으로 만들었다):

  | 보낸 사람 (`X-Actor-Id`) | 호출 | 응답 | 막는 단계 |
  |---|---|---|---|
  | 2 `requester2` | `GET /api/requests/8` | 200. 남의 요청 내용이 모두 보인다 (20:03) | M5-2 |
  | 2 `requester2` | `PUT /api/requests/8` | 200. 금액이 1원으로 바뀌었다 (20:04) | M5-2 |
  | 999999 (없는 사용자) | `PUT /api/requests/8` | 200. 금액이 2원으로 바뀌었다 (20:05) | M4-6 |
  | 5 `auditor1` | `PUT /api/requests/8` | 200. 금액이 3원으로 바뀌었다 (20:06) | M5-1 |
  | 5 `auditor1` | `POST /api/requests` | 201. 9번 요청의 작성자가 5가 됐다 (20:06) | M5-1 |

  - 세 번 수정하는 동안 응답의 `requesterId`는 계속 1이었다. 내용은 남이 바꿨는데 작성자는 그대로라서, 요청만 보면 `requester1`이 쓴 것처럼 보인다.
  - 수정은 행위자가 실제로 있는 사용자인지도 확인하지 않는다. 생성은 작성자를 DB에서 찾으므로 없는 사용자면 실패한다.
- 확인하지 않은 것:
  - DB에 남은 값과 감사 로그 건수. 이번에는 응답만 보았다.
  - 승인자(3번)가 요청을 만드는 것, 없는 사용자의 조회와 목록. 위와 같은 종류라 생략했다.
  - 로그인한 상태에서 남의 요청에 접근하는 것(M4 뒤).
- 배운 것:
  - 요청에 적힌 값만 믿으면 누구든 될 수 있다. "누구인지"를 서버가 직접 확인하는 것이 인증이고 M4에서 만든다.
  - 누구인지 확인해도 "해도 되는 사람인지"는 따로 봐야 한다. 이것이 인가이고 M5에서 만든다.
- 다음에 할 일: D6(인증 방식: 세션 또는 JWT)을 정한다. 첫 동작은 PLAN 7.1의 비교를 읽고 고른 이유를 0장의 기록 표에 한 줄로 쓰는 것이다.

## 2027-01-01 · M4-1 Spring Security 추가, 모든 주소가 잠기는 것 확인

- 한 일:
  - Spring Security를 넣고 아무 설정 없이 서버와 테스트가 어떻게 바뀌는지 먼저 보았다. 그다음 보안 설정 `SecurityConfig`(`security` 패키지)를 만들었다(`b3e42d2`).
  - 로그인 없이 열어 둔 것은 `GET /health`, `POST /api/auth/signup`, `POST /api/auth/login` 셋이다. 나머지는 모두 로그인이 필요하다(기본 거부). 가입과 로그인 API는 아직 없다.
  - 기존 컨트롤러 테스트 두 클래스에는 `@WithMockUser`(테스트를 로그인한 상태로 돌려 주는 표시)를 붙였다. 서버의 요청 API를 잠시 열어 두는 방법도 있었지만, 임시 조치를 잊었을 때 서버가 열린 채로 남지 않도록 테스트 쪽에 두었다. M4-6에서 실제 로그인으로 바꾼다.
  - CSRF 방어는 꺼 두었다. M4-5에서 켠다.
- 확인한 것:

  | 상태 | `GET /health` (실제 서버) | 전체 테스트 |
  |---|---|---|
  | 의존성만 추가 | 401 (20:17). 없는 주소도 401 (20:19) | 105개 중 52개 실패 (20:20) |
  | 테스트용 스타터와 `@WithMockUser` 추가 | 확인하지 않음 | 105개 중 47개 실패 (20:27) |
  | `SecurityConfig` 추가 | 200 (20:37) | 108개 통과 (20:36) |

  - 52개는 조회 6개가 401, 바꾸는 요청(`POST`, `PUT`, `DELETE`) 46개가 403이었다. 로그인한 상태로 돌리자 조회 6개는 통과했고 46개는 그대로 403이었다. CSRF 방어를 끄자 46개도 통과했다. 그래서 이 403은 역할이나 로그인 때문이 아니라 CSRF 방어가 낸 것이다.
  - 새 테스트 `SecurityConfigTest` 3개: 임시 헤더만 있고 로그인하지 않은 조회는 403, 명단에 없는 주소도 403, 가입·로그인 주소는 막히지 않고 404(API가 아직 없다).
  - 실제 서버에서 `X-Actor-Id: 1`만 붙인 `GET /api/requests/8`이 403이다(20:37). M4 전 확인에서 헤더만 바꿔 조회·수정했던 요청이다.
- 확인하지 않은 것:
  - 미인증 응답은 아직 401이 아니라 403이고 본문이 비어 있다. `code`와 `message`가 없다. 컨트롤러에 닿기 전에 막혀 `GlobalExceptionHandler`를 거치지 않는다. M4-4에서 401과 공통 오류 모양으로 맞춘다. 그래서 필수 시나리오 2번은 아직 통과가 아니고, 필수 보안 테스트 시나리오는 0 / 10이다.
  - `SecurityConfig`를 일부러 전부 열어 새 테스트가 실패하는지는 해 보지 않았다.
  - 로그인한 사람이 남의 요청에 접근하는 것(M5). 행위자는 아직 `X-Actor-Id`에서 읽는다(M4-6).
- 배운 것:
  - 필터는 컨트롤러 앞의 검문소다. 여기서 막히면 컨트롤러 코드는 실행되지 않는다.
  - 403이 왔다고 권한 검사가 동작한 것은 아니다. 어느 검사가 냈는지 따로 확인해야 한다.
  - 로그인한 척하는 테스트만 있으면 보안 설정이 전부 열려 있어도 모른다. 로그인하지 않은 호출이 막히는지 보는 테스트가 따로 필요하다.
  - 직접 만든 보안 설정이 있으면 Spring Boot의 기본 보안 설정은 쓰이지 않는다. 기본 로그인 방식도 함께 없어져 미인증 응답이 401에서 403으로 바뀌었다.
- 문제가 있었다면:
  - 발견: 의존성만 넣었을 때 실제 서버의 `/health`는 401인데 `HealthControllerTest`는 200으로 통과했다.
  - 원인: 이 테스트는 서버의 일부만 띄운다(`@WebMvcTest`). 여기에 보안 필터를 넣어 주는 설정은 Spring Boot 4.2.0에서 `spring-boot-starter-security-test`가 가져오는 모듈에 있는데 그 스타터가 없었다. 그래서 필터 없이 통과했다.
  - 해결: 그 스타터를 넣고, `SecurityConfig`를 `@Import`로 지정했다.
  - 검증: 스타터를 넣자 이 테스트가 401로 실패해 실제 서버와 같아졌고(20:23), 설정을 지정한 뒤 200으로 통과했다. 실제 서버도 200이다.
- 다음에 할 일: M4-2(회원가입). 첫 동작은 가입 본문에 `"roles": ["APPROVER"]`를 넣어 보내면 400으로 거절할지, 무시하고 REQUESTER로 만들지 정하는 것이다.

## 2027-01-02 · M4-2 회원가입: 비밀번호 해시, 입력 검증, 로그인 ID 중복

- 한 일:
  - 회원가입 API `POST /api/auth/signup`을 만들었다(`1b22588`). 비밀번호는 BCrypt 해시로 저장하고, 역할은 서버가 REQUESTER로 정한다(D5). 가입 양식(`SignupRequest`)에 역할 칸이 없어 본문에 `roles`를 넣어도 무시된다.
  - 입력 규칙을 넣었다(`5ad86b2`). 로그인 ID는 영어 소문자·숫자·`_`로 4~30자, 비밀번호는 8자 이상이면서 UTF-8로 72바이트 이하, 표시 이름은 공백만은 안 되고 30자 이하다.
  - 거절된 비밀번호의 원문이 서버 로그에 남던 것을 막았다(`5ad86b2`). 아래 "문제가 있었다면"에 적었다.
  - 이미 있는 로그인 ID로 가입하면 409 `DUPLICATE_USERNAME`으로 답한다(`0fd7733`). 오류 `code`는 모두 여덟 개가 됐다.
- 정한 것:
  - 역할을 몰래 넣은 가입은 400으로 거절하지 않고 무시한다. 요청을 만들 때 본문의 상태와 작성자를 무시하는 것과 같은 방식이다(R11).
  - 중복은 먼저 조회하지 않고 DB의 유일 제약에 맡긴다. 저장을 시도하고 DB가 거절하면 409로 바꾼다. 먼저 조회하는 방식은 같은 ID로 두 명이 동시에 가입하면 둘 다 조회를 통과할 수 있다.
  - 특수문자 필수 같은 비밀번호 구성 규칙은 두지 않는다.
- 확인한 것:
  - 가입 테스트 `SignupControllerTest` 13개: 성공(응답에 비밀번호와 해시가 없고, 저장된 값이 원문이 아니며 원문과 대조하면 맞는다), 역할 무시, 비밀번호 7자·8자·누락·72바이트·75바이트, 이메일 모양과 대문자 ID, 공백 이름, 중복, 로그에 원문이 남지 않는 것 2개.
  - 전체 테스트 121개 통과(12:31, 결과 파일의 `<testcase` 수).
  - 규칙을 넣기 전에 한글 25자(75바이트) 비밀번호가 500인 것을 테스트로 먼저 확인했고, 넣은 뒤 400이 됐다.
  - 실제 서버(Postman, 12:34): 본문에 `APPROVER`를 넣은 가입은 201이고 역할은 REQUESTER, 같은 내용을 다시 보내면 409, 7자 비밀번호는 400. 서버 로그에는 `요청 거절: VALIDATION_FAILED [Size(password)]`만 남았다.
  - DB: 가입한 사용자의 해시는 `$2a$`로 시작하는 60글자이고 역할은 REQUESTER 하나다.
- 확인하지 않은 것:
  - 같은 ID로 정말 동시에 가입하는 것. 차례로 두 번 가입하는 것만 보았다. 두 경우 모두 DB의 유일 제약이 거절하므로 같은 처리를 지날 것으로 예상한다.
  - 로그인 ID와 표시 이름의 길이 경계(3자·4자, 30자·31자), 로그인 ID 누락.
  - 403, 404, 409 등 다른 거절의 새 로그 문구를 확인하는 자동화 테스트.
- 한계:
  - 409로 답하므로 어떤 로그인 ID가 있는지 가입으로 알아볼 수 있다. 중복을 알려 주어야 하는 가입의 성격 때문이고, 시도 횟수 제한은 MVP에 없다.
  - 중복 가입이 거절될 때 DB 오류 로그 두 줄에 시도한 로그인 ID가 남는다.
  - 잘못된 본문·없는 주소·허용하지 않는 방식은 이제 로그에 예외 이름만 남는다. 값이 새지 않는 대신 원인을 찾을 단서가 줄었다.
- 배운 것:
  - 해시는 되돌릴 수 없고, 로그인할 때는 입력한 값을 저장된 해시와 대조한다. 같은 비밀번호도 해시는 매번 다르다.
  - `@Size`는 글자 수를 센다. 한글은 UTF-8에서 한 글자가 3바이트라서 바이트 제한은 따로 확인해야 한다.
  - 컨트롤러에 `@Valid`가 없으면 규칙을 적어 두어도 검사하지 않는다.
  - 로그도 비밀번호가 새는 길이다. DB에 해시만 두어도 로그에 원문이 남으면 소용없다.
- 문제가 있었다면:
  - 발견: 입력 규칙을 넣은 뒤 테스트 결과 파일에서 로그를 찾아보니 거절된 비밀번호의 원문이 `rejected value [...]`로 찍혀 있었다(12:23). M2-5에서 비밀번호를 받게 되면 확인하기로 적어 둔 항목이다.
  - 원인: M2-5에서 400의 원인을 남기려고 켠 `log-resolved-exception: true`가 예외의 문장을 그대로 적는다. 그 문장에 입력한 값이 들어 있다. 따옴표를 빠뜨려 깨진 JSON에서도 원문이 남았다.
  - 해결: 설정을 끄고 `GlobalExceptionHandler`가 직접 한 줄을 남기게 했다. 검증 실패는 규칙 이름과 칸 이름만, 스프링 예외는 예외 이름만 적는다.
  - 검증: 콘솔 출력에 원문이 없어야 한다는 테스트 둘을 먼저 써서 12개 중 2개 실패를 보았고(12:25), 고친 뒤 통과했다. 실제 서버의 로그에도 원문이 없었다.
- 다음에 할 일: M4-3(로그인). 첫 동작은 PLAN 8.6의 M4-3을 읽고, 로그인 요청을 받는 방법(Spring Security의 폼 로그인을 쓸지, JSON을 받는 API를 직접 만들지)을 정하는 것이다.

## 2027-01-02 · M4-3 세션 로그인과 내 정보

- 한 일:
  - DB의 사용자와 역할을 Spring Security에 연결했다(`5031a95`). `LoginUserService`가 로그인 ID로 사용자를 찾아 `LoginUser`(세션에 보관할 신분증: 번호, 로그인 ID, 역할)를 만든다. 역할 이름 앞에는 이때만 `ROLE_`을 붙인다.
  - 로그인 `POST /api/auth/login`과 내 정보 `GET /api/auth/me`를 만들었다(`25c54bd`). 비밀번호 대조는 `AuthenticationManager`에 맡기고, 성공하면 세션 번호를 바꾼 뒤 신분증을 세션에 보관한다.
  - 로그인 실패는 이유와 상관없이 401 `LOGIN_FAILED`와 같은 문구로 답한다. 오류 `code`는 모두 아홉 개가 됐다.
- 정한 것:
  - Spring의 폼 로그인을 쓰지 않고 JSON을 받는 API를 직접 만들었다. 가입과 주고받는 모양을 맞추기 위해서다. 대신 세션 저장과 세션 번호 교체를 직접 해야 한다.
  - 비밀번호를 서비스에서 직접 대조하지 않는다. 먼저 사용자를 찾고 없으면 바로 거절하는 방식은 없는 ID일 때 응답이 빨라져 ID가 있는지 짐작할 수 있다.
  - 로그인 요청에는 길이 규칙을 두지 않는다. 길이가 맞지 않는 비밀번호도 틀린 비밀번호로 답한다.
- 확인한 것:
  - `LoginUserServiceTest` 2개: 역할이 둘인 사용자의 번호와 역할, 없는 ID는 예외.
  - `LoginControllerTest` 6개: 로그인 뒤 같은 세션으로 잠긴 주소에 들어갈 수 있다, 틀린 비밀번호와 없는 ID의 응답 본문이 같다, 로그인하면 세션 번호가 바뀐다, 틀린 비밀번호가 로그에 없다, 로그인 뒤 `/api/auth/me`는 200, 로그인 전에는 403.
  - 세션 번호를 바꾸는 줄을 일부러 빼면 `login_success_changesSessionId`만 실패하는 것을 보고 되돌렸다(15:04).
  - 전체 테스트 129개 통과(15:06, 결과 파일의 `<testcase` 수).
  - 실제 서버(Postman): 로그인 전 `/api/auth/me`는 403, 로그인은 200, 같은 요청을 다시 보내면 헤더 없이 쿠키만으로 200. 다시 로그인하니 `JSESSIONID`의 앞 네 글자가 바뀌었다. 쿠키의 `HttpOnly`는 `true`다.
  - 틀린 비밀번호와 없는 ID는 둘 다 401이고 응답 크기가 423 B로 같았다.
  - 틀린 로그인의 응답 시간을 다섯 번씩 쟀다(로컬, `curl`). 있는 ID는 0.072~0.083초(중앙값 0.072), 없는 ID는 0.068~0.074초(중앙값 0.068)였다.
- 확인하지 않은 것:
  - 로그인 ID나 비밀번호가 빈 로그인 요청의 응답.
  - 세션에 보관된 신분증에서 비밀번호 해시가 지워지는지.
  - 실제 서버 콘솔의 로그인 성공·실패 로그. 원문이 남지 않는 것은 테스트로만 보았다.
- 한계:
  - 응답 시간의 차이가 완전히 없어진 것은 아니다. 중앙값이 약 4밀리초 다르다. 있는 ID일 때 역할을 읽는 조회가 한 번 더 있기 때문으로 짐작한다(재 보지 않았다).
  - 로그인 시도 횟수 제한과 계정 잠금은 MVP에 없다.
  - 역할은 로그인할 때 세션에 담긴다. 그 뒤 DB에서 역할이 바뀌어도 다시 로그인하기 전까지 세션의 역할은 그대로다. MVP에는 역할을 바꾸는 기능이 없다.
  - 세션은 서버의 메모리에 있어 서버를 다시 켜면 사라진다. 유지 시간은 기본값을 쓰고 따로 정하지 않았다.
  - 쿠키의 `Secure`가 `false`다. 로컬이 HTTP라서 그렇고, 배포한다면 HTTPS와 함께 켜야 한다.
  - 미인증 응답은 아직 403이고 본문이 비어 있다(M4-4). 행위자는 아직 `X-Actor-Id`에서 읽는다(M4-6). 로그인했어도 헤더의 숫자를 바꾸면 남인 척할 수 있다.
- 배운 것:
  - 세션은 보관함, 쿠키에 담긴 세션 번호는 번호표다. 번호표를 가진 사람이 곧 그 사람으로 통하므로 비밀번호처럼 다룬다.
  - 세션 고정 공격은 공격자가 아는 번호표로 남이 로그인하게 만드는 것이다. 로그인하는 순간 번호를 바꾸면 막힌다.
  - 응답 문구를 같게 해도 걸리는 시간이 다르면 정보가 샌다.
- 문제가 있었다면:
  - 커밋하기 전에 바뀐 파일이 예상한 8개가 아니라 9개였다. 고칠 예정이 없던 `LoginUser`에 7줄이 들어가 있었다. 마지막 커밋 상태로 되돌리고 전체 테스트를 다시 돌린 뒤 커밋했다. 테스트는 그 상태로도 통과했으므로 파일 개수를 세지 않았다면 그대로 올라갔을 것이다.
- 다음에 할 일: M4-4(로그아웃과 미인증 401). 첫 동작은 PLAN 8.6의 M4-4를 읽고, 로그인하지 않은 호출이 401과 `code`·`message`를 답해야 한다는 테스트를 쓰는 것이다.

## 2027-01-02 · M4-4 미인증 401과 로그아웃

- 한 일:
  - 로그인하지 않은 호출이 401과 `code`·`message`로 답하게 했다(`7926b1a`). 전에는 403에 빈 본문이었다. `code`는 `UNAUTHENTICATED`이고, 오류 `code`는 모두 열 개가 됐다.
  - 로그아웃 `POST /api/auth/logout`을 만들었다(`e47063a`). 서버의 세션을 지운다. 로그인한 사용자만 부를 수 있다.
  - Spring Security가 기본으로 열어 두는 `/logout` 주소를 껐다(`e47063a`).
  - 로그인하지 않은 호출에는 세션을 만들지 않게 했다(`a7308de`).
  - 필수 보안 시나리오를 모을 테스트 클래스 `AccessControlScenarioTest`를 만들고 2번(로그인 없이 보호된 API 호출)을 넣었다.
- 정한 것:
  - 401의 본문을 보안 설정에서 직접 쓰지 않고 `GlobalExceptionHandler`로 넘긴다. 오류 응답의 모양과 로그가 한곳에 모인다.
  - `AuthenticationException` 전체가 아니라 `InsufficientAuthenticationException`만 401로 답한다. 전체를 잡으면 로그인 중에 DB가 고장 난 경우까지 "로그인이 필요합니다"로 답하게 된다.
  - 로그아웃은 직접 만든 주소 하나만 쓴다. 기본 `/logout`은 출입 명단을 확인하기 전에 처리돼서 명단에 없는데도 동작했다.
- 확인한 것:
  - 필수 보안 시나리오 2번 통과. 1 / 10이 됐다.
  - 기본 `/logout`을 끄기 전에는 로그인하지 않은 GET이 302(로그인 화면으로 이동)였고, 끈 뒤에는 GET과 POST 모두 401이다.
  - 로그아웃 테스트 2개: 로그아웃하면 세션이 무효가 되고 같은 세션으로 `/api/auth/me`를 부르면 401, 로그인하지 않은 로그아웃은 401.
  - 전체 테스트 134개 통과(15:53, 결과 파일의 `<testcase` 수).
  - 실제 서버(Postman): 로그인한 뒤 `/api/auth/me`는 200, 로그아웃한 뒤 똑같은 요청은 401이다. 두 번 모두 쿠키의 `JSESSIONID` 앞부분이 같았다. 쿠키는 그대로인데 서버가 더는 알아보지 않는다.
  - 실제 서버(`curl`): 로그인하지 않은 호출의 응답에 `Set-Cookie: JSESSIONID`가 있었는데 고친 뒤 없어졌다. 본문이 깨진 가입 요청은 401이 아니라 400 `MALFORMED_REQUEST`다.
- 확인하지 않은 것:
  - 기본 `/logout`을 끄기 전의 POST. GET에서 테스트가 멈춰 보지 못했다.
  - 실제 서버 콘솔의 로그아웃 로그와 미인증 거절 로그.
  - 로그인했지만 역할이 모자랄 때의 403 본문(M5).
- 한계:
  - 로그아웃해도 브라우저의 쿠키는 지우지 않는다. 서버에 세션이 없어 쓸모는 없다.
  - 로그아웃은 그 세션 하나만 끝낸다. 같은 사용자가 다른 기기에서 로그인한 세션은 남는다.
  - CSRF 방어가 아직 꺼져 있다(M4-5).
  - 행위자는 아직 `X-Actor-Id`에서 읽는다(M4-6).
- 배운 것:
  - 401은 "누구인지 모른다", 403은 "누구인지는 알지만 안 된다"이다.
  - 세션 방식은 서버가 보관함을 비우면 로그아웃이 바로 적용된다. D6에서 세션을 고른 이유가 실제로 확인됐다.
  - 출입 명단에 적지 않았다고 모두 막힌 것은 아니다. 라이브러리가 기본으로 켜 둔 기능도 확인해야 한다.
- 문제가 있었다면:
  - 발견: 실제 서버에서 로그인하지 않은 호출의 응답에 `Set-Cookie: JSESSIONID`가 있었다(15:49). 누구나 부를 때마다 서버에 빈 세션이 쌓일 수 있다.
  - 원인: Spring Security는 로그인한 뒤 원래 가려던 화면으로 돌려보내려고 막힌 요청을 세션에 저장한다. 이 프로젝트에는 화면이 없어 필요 없는 기능이다.
  - 해결: 막힌 요청을 저장하지 않는 `NullRequestCache`로 바꿨다. `requestCache`를 `disable()`로 끄면 소스상 세션에 저장하는 기본 부품이 다시 쓰여서 이 방법을 골랐다.
  - 검증: 미인증 호출 뒤 세션이 없어야 한다는 테스트를 더했고, 실제 서버에서 `JSESSIONID`가 나오지 않는 것을 보았다.
- 다음에 할 일: M4-5(CSRF 방어). 첫 동작은 PLAN 8.6의 M4-5를 읽고, CSRF를 켰을 때 지금 테스트가 몇 개 실패하는지 보는 것이다.

## 2027-01-02 · M4-5 CSRF 방어

- 한 일:
  - 꺼 두었던 CSRF 방어를 켰다(`64d97cc`). 바꾸는 요청(`POST`, `PUT`, `DELETE`)은 헤더 `X-CSRF-TOKEN`에 올바른 토큰이 있어야 한다. 조회(`GET`)는 검사하지 않는다.
  - 토큰을 받아 가는 주소 `GET /api/auth/csrf`를 만들었다(`64d97cc`). 로그인하기 전에도 부를 수 있다.
  - 토큰이 없거나 틀리면 403과 `code`·`message`로 답한다(`64d97cc`). `code`는 `CSRF_TOKEN_INVALID`이고, 오류 `code`는 모두 열한 개가 됐다.
  - 로그인하면 그 전에 받은 토큰을 버리게 했다(`b8dd839`).
- 정한 것:
  - 토큰은 쿠키가 아니라 세션에 보관한다. 비교할 값을 서버가 갖고 있고, Spring Security의 기본값이다. 쿠키 방식의 장점은 화면 쪽 라이브러리가 토큰을 헤더로 옮겨 주는 것인데 이 프로젝트에는 화면이 없다.
  - 가입과 로그인에도 토큰을 요구한다. 로그인을 빼면 공격자가 피해자를 몰래 공격자 계정으로 로그인시킬 수 있다.
  - 토큰이 없을 때와 틀릴 때의 응답은 같게 한다. 어느 쪽인지는 서버 로그의 예외 이름으로만 구분한다. 예외의 문장에는 보낸 토큰이 그대로 들어 있어 로그에 적지 않는다.
- 확인한 것:
  - CSRF 방어를 켜자 134개 중 68개가 실패했고 68개 모두 403이었다(20:38). 모두 바꾸는 요청을 보내는 테스트다.
  - 새 테스트 4개: 토큰 없는 로그인은 403, 받은 토큰은 통과, 다른 세션의 토큰은 403, 로그인 전의 토큰은 로그인 뒤 403이고 다시 받은 토큰은 통과.
  - 기존 테스트의 바꾸는 요청 33곳에는 테스트 도구 `csrf()`로 올바른 토큰을 붙였다. 전체 138개 통과(21:53, 결과 파일의 `<testcase` 수).
  - 실제 서버(Postman, 21:55 ~ 22:02):

    | 순서 | 보낸 것 | 응답 |
    |---|---|---|
    | 1 | 토큰 없이 로그인 (비밀번호는 맞음) | 403 `CSRF_TOKEN_INVALID` |
    | 2 | `GET /api/auth/csrf` | 200 |
    | 3 | 2의 토큰을 붙여 로그인 | 200 |
    | 4 | 로그인한 상태에서 2의 토큰으로 로그아웃 | 403 `CSRF_TOKEN_INVALID` |
    | 5 | 토큰을 다시 받아 로그아웃 | 200 |

- 확인하지 않은 것:
  - 다른 사이트에서 브라우저로 보내는 실제 CSRF 공격. 토큰이 없거나 틀린 요청이 막히는 것까지 보았다.
  - 로그인에 실패했을 때 토큰이 그대로인지.
  - 토큰 없는 403과 토큰 발급 주소의 테스트가 구현 전에 실패하는 모습은 보지 못했다.
- 한계:
  - 토큰 없이 바꾸는 요청을 보내면 막히면서도 서버에 세션이 생긴다. 실제 서버에서 첫 요청의 로그는 `MissingCsrfTokenException`, 바로 다음 요청은 `InvalidCsrfTokenException`이었다. 첫 요청 때 세션과 토큰이 만들어졌다는 뜻이다. M4-4에서 없앤 "미인증 호출의 세션"이 바꾸는 요청에서는 다시 생긴다.
  - 로그인한 뒤에는 토큰을 다시 받아야 한다.
  - 토큰의 보관 장소가 두 곳(CSRF 검사의 기본값, `LoginService`)에 따로 정해져 있다. 한쪽을 바꾸면 다른 쪽도 바꿔야 한다.
  - 행위자는 아직 `X-Actor-Id`에서 읽는다(M4-6).
- 배운 것:
  - 브라우저는 쿠키를 자동으로 붙인다. 그래서 쿠키만 보고 본인의 요청이라고 믿으면 안 된다.
  - 출입 명단(`permitAll`)은 로그인 검사만 면제한다. 토큰 검사는 그보다 앞에 있어서, 로그인하지 않은 사람이 토큰 없이 로그아웃을 부르면 401이 아니라 403이다.
  - 라이브러리의 기능을 직접 만든 것으로 바꾸면, 그 기능이 함께 해 주던 일도 빠진다.
  - 부품(필드)은 클래스 위쪽에 두고 메서드 안에서는 쓰기만 한다. `private`은 메서드 안에 적을 수 없다.
- 문제가 있었다면:
  - 발견: 로그인 전에 받은 토큰이 로그인한 뒤에도 통했다. 소스를 읽다가 의심한 것을 테스트로 옮겨 확인했다. 403이어야 할 로그아웃이 200이었다(20:57).
  - 원인: Spring Security의 기본 로그인은 로그인할 때 CSRF 토큰도 바꾼다. 이 프로젝트는 로그인 API를 직접 만들어 그 처리가 빠졌고, 세션 번호만 바꾸고 있었다. 공격자가 미리 만든 세션으로 피해자를 로그인하게 만들면, 세션 번호는 바뀌어도 토큰은 공격자가 아는 값 그대로 남는다.
  - 해결: 기본 로그인이 쓰는 `CsrfAuthenticationStrategy`를 `LoginService`에서 불러 예전 토큰을 버린다.
  - 검증: 실패하던 테스트가 통과했다. 실제 서버에서도 로그인에 쓴 토큰을 로그인 뒤에 다시 쓰면 403이고, 새로 받은 토큰은 200이다.
- 다음에 할 일: M4-6(행위자를 로그인 정보에서 읽기). 첫 동작은 `CurrentActorProvider`의 새 구현(로그인한 사용자의 id를 돌려준다)의 테스트를 먼저 쓰는 것이다.
