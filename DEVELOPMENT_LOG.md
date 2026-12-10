## 2026-12-09 · M0-1
- 한 일: IntelliJ에서 Spring Boot 4.2.0 프로젝트 생성(Java 21, Gradle, 의존성 4개: Spring Web, Spring Data JPA, Validation, MySQL Driver). .gitignore에 .env 추가. Git 저장소를 만들고 첫 커밋.
- 확인한 것: 서버를 실행하면 "Failed to configure a DataSource" 오류로 실패한다(DB 설정이 아직 없어서 예상된 결과). git check-ignore -v .env 로 .env가 Git에서 제외되는 것을 확인.
- 배운 것: JPA가 서버 시작 때 DB 연결을 요구하는데, DB 주소(url)를 아직 적지 않아서 실패한다. 아직 완전히 이해하지는 못했다. M0-3에서 DB를 연결하며 다시 확인한다.
- 문제가 있었다면: 첫 커밋의 추가 줄 수(476줄)가 PLAN.md 분량에 비해 너무 적다는 지적을 받았다 → wc -l 로 확인하니 PLAN.md와 DEVELOPMENT_LOG.md가 빈 파일이었다 → 내용을 채웠다 → wc -l 로 줄 수를 다시 확인한 뒤 두 번째 커밋으로 올렸다.
- 다음에 할 일: - 다음에 할 일: M0-2 — 프로젝트 루트에 docker-compose.yml을 만들고 MySQL 서비스를 정의한다.