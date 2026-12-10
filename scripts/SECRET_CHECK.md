# Secret check

이 컴퓨터에서는 커밋과 푸시 전에 자동 검사합니다.

```sh
git add . && git commit -m "Update" && git push
```

실제 비밀번호/API 키는 환경변수나 제외된 `.env`에 보관하세요. 기본 `application.yaml`은 환경변수 참조만 사용하면 커밋할 수 있습니다. 로컬 프로필 설정, 로그, 개인 키는 제외합니다. 예제에는 `YOUR_DB_PASSWORD` 같은 대체값만 넣으세요.

검사가 차단되면 출력된 파일·줄을 확인하고 비밀값을 로컬 설정으로 옮기세요. 검사를 우회하지 마세요. 자동 검사는 모든 개인정보나 비밀을 완벽히 탐지하지 못합니다.

다른 컴퓨터에서 복제한 경우 Python 3와 Gitleaks를 설치한 다음 `sh scripts/install-hooks.sh`를 실행하세요. Git 훅은 복제만으로 활성화되지 않습니다.
