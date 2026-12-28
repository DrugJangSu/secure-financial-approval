# Secure Financial Approval System

보안 중심 재정·예산 승인 관리 시스템. 예산 집행 요청이 작성 → 제출 → 승인·반려로 흘러가는 동안, 서버가 역할·소유권·상태를 검증하고 모든 변경을 기록으로 남기는 Spring Boot 백엔드를 목표로 하는 개인 포트폴리오 프로젝트다.

실제 기관의 화면·규정·데이터는 쓰지 않는다. 일반적인 예산 집행 승인 절차를 바탕으로 한 가상 시스템이고, 계정과 데이터도 모두 가상이다.

## 현재 상태

M0(개발 환경), M1(엔티티와 저장소), M2(집행 요청 API)를 끝냈고, 다음은 M3(제출·승인·반려의 상태 전이)다. 지금 있는 것은 집행 요청의 생성, 단건 조회, 내 요청 목록, 수정 API와 입력 검증, 그리고 `code`와 `message` 두 칸으로 답하는 공통 오류 응답이다.

로그인과 권한 검사는 아직 없다. 요청을 보낸 사람은 임시로 요청 헤더 `X-Actor-Id`로 받고, 이 방식은 로컬 실행과 테스트에서만 켜진다. 그래서 지금은 다른 사용자의 요청을 조회하고 수정할 수 있다. 이것을 서버에서 막고 테스트로 보이는 것이 이 프로젝트의 목표이며, 목표로 삼은 필수 보안 테스트 시나리오 10개([PLAN.md](PLAN.md) 1.5)는 아직 하나도 검증하지 않았다.

전체 계획은 [PLAN.md](PLAN.md), 진행 기록은 [DEVELOPMENT_LOG.md](DEVELOPMENT_LOG.md)에 있다.

## 필요한 것

- JDK 21
- Docker (Docker Compose 포함)

Gradle은 따로 설치하지 않아도 된다. 저장소에 들어 있는 `./gradlew`가 맞는 버전을 준비한다.

확인한 환경: macOS, JDK 21(Temurin), Docker Desktop.

## 실행 방법

모든 명령은 프로젝트 루트에서 실행한다.

1. 환경 파일을 만든다. `.env.example`을 `.env`로 복사한 뒤 두 비밀번호 값을 직접 정한 값으로 바꾼다.

   ```sh
   cp .env.example .env
   ```

   값에는 따옴표, 달러 기호, 역슬래시, 샵 기호를 넣지 않는다. Docker Compose와 Spring이 같은 파일을 읽는데, 이 문자들을 서로 다르게 해석한다.

2. MySQL 컨테이너 두 개(개발용, 테스트용)를 띄운다.

   ```sh
   docker compose up -d
   docker compose ps
   ```

   처음 실행할 때는 이미지를 내려받고 DB를 준비하느라 시간이 걸릴 수 있다. 아래 명령의 출력에 `port: 3306` 줄이 보이면 준비가 끝난 것이다.

   ```sh
   docker compose logs mysql | grep "ready for connections"
   ```

3. 서버를 실행한다.

   ```sh
   ./gradlew bootRun
   ```

   로그에 `Started SecureFinancialApprovalApplication`이 나오면 실행된 것이다. 끌 때는 `Ctrl + C`.

4. 다른 터미널에서 확인한다.

   ```sh
   curl -i http://localhost:8080/health
   ```

   `HTTP/1.1 200`과 `{"status":"UP"}`이 나온다.

## 테스트

```sh
./gradlew test
```

MySQL 컨테이너가 떠 있어야 한다. 테스트는 `test` 프로필로 실행되어 테스트용 DB에만 연결한다.

## 포트

| 포트 | 용도 |
|---|---|
| 8080 | 애플리케이션 |
| 3308 | 개발용 MySQL (DB 이름 `sfas`) |
| 3309 | 테스트용 MySQL (DB 이름 `sfas_test`) |

MySQL 포트는 `127.0.0.1`에만 열려 있어 같은 컴퓨터에서만 접속된다.

## 설정 구조

- `.env`: DB 이름, 계정, 비밀번호. Git에 올리지 않는다. 어떤 키가 필요한지는 `.env.example`에 있다.
- `docker-compose.yml`: `.env`의 값으로 MySQL 컨테이너 두 개를 만든다.
- `src/main/resources/application.yaml`: `.env`를 읽어 DB에 접속한다. 프로필을 지정하지 않으면 `local`(개발용 DB), 테스트에서는 `test`(테스트용 DB)가 쓰인다.

## 비밀 값 관리

비밀번호 같은 값은 `.env`에만 두고, 저장소에 올라가는 파일에는 `${이름}` 형태의 참조만 적는다. 커밋과 push 직전에 비밀 값이 섞였는지 검사하는 Git 훅을 쓴다. 훅은 저장소를 받는 것만으로는 켜지지 않으므로, 이 저장소에 커밋하려면 한 번 설치한다(Python 3와 Gitleaks 필요).

```sh
sh scripts/install-hooks.sh
```

자세한 내용은 [scripts/SECRET_CHECK.md](scripts/SECRET_CHECK.md)에 있다.

## 알려진 한계 (M2 시점)

- 위 절차의 명령은 작성자 환경에서 하나씩 확인했다. 새 폴더에 저장소를 받아 처음부터 따라 해 보는 검증은 문서화 단계(M8)에서 한다.
- macOS에서만 확인했다.
- 인가가 없다. 헤더 `X-Actor-Id`의 값만 바꾸면 다른 사용자의 요청을 조회하고 수정할 수 있다(M5에서 막는다).
- 오류 응답은 틀린 칸이 어느 것인지 알려 주지 않는다. 그 정보는 서버 로그에만 남는다.
- 처리 방법을 따로 정하지 않은 스프링 표준 예외는 500으로 답한다. 응답에 내부 정보는 나가지 않는다.
- 요청 목록을 페이지로 나누지 않는다.
