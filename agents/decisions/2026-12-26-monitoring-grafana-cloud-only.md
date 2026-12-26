# 모니터링은 Grafana Cloud 하나로

- 날짜: 2026-12-26
- 상태: 확정

## 결정

- app 서버에는 Alloy 만 둔다. Alloy 가 서버 안에서 지표를 긁고 로그 · 트레이스를 받아 Grafana Cloud 로 보낸다
- 자체 모니터링 서버(Prometheus · Loki · Grafana · nginx)와 `cd-monitoring.yml` 은 없앤다
- 알림 규칙 · 대시보드는 `monitoring/grafana-cloud/` 만 원본으로 두고 `apply.sh` 로 적용한다
- 서버가 통째로 죽는 경우는 "메인 서버 응답 없음" 규칙이 잡는다. prod `storix-api` 의 `up` 이 10분 동안 하나도 안 들어오면 울린다
- 지표 S3 백업은 prod app 서버의 `metrics-backup` 컨테이너가 Cloud 에서 읽어 올린다. dev 는 띄우지 않는다
- app 서버 9100 은 배포 헬스체크용으로 호스트 127.0.0.1 에만 연다

## 이유

- 같은 데이터를 자체 서버와 Cloud 에 두 번 보내고, 알림도 두 곳에서 관리하고 있었다
- 알림은 이미 Cloud 로 옮겼고(#462), 모니터링 서버는 t4g.small 한 대를 계속 켜 둬야 한다
- Cloud 는 우리 서버를 긁으러 오지 않아서 밖으로 보내는 방식만 쓸 수 있다. 서버 안에서 긁으면 app 이 응답하지 않는 경우는 `up=0` 으로 그대로 잡힌다

## 다른 선택지

| 선택지 | 안 고른 이유 |
| --- | --- |
| 자체 서버를 계속 같이 두기 | 서버 비용과 관리할 곳이 두 배 |
| Cloud Metrics Endpoint 로 Cloud 가 직접 긁기 | actuator 를 인증 붙여 밖에 열어야 하고, 인프라 지표 때문에 Alloy 는 어차피 남는다 |
| 지표 백업을 GitHub Actions 예약 실행으로 | OIDC 역할을 새로 만들어야 한다. prod 서버는 이미 같은 버킷에 로그를 쓰고 있다 |

## 범위 밖

- 밖에서 health 를 찌르는 Synthetic Monitoring 은 public health 경로가 없어 다음 작업으로 둔다
- 보안 그룹 9100 · Parameter Store `MONITORING_HOST` · `LOKI_*` 정리는 prod 가 Cloud 로 보내는 걸 확인한 뒤 손으로 한다
- 모니터링 EC2 는 prod Release 뒤 컨테이너를 내리고 중지해 둔다. 1~2주 문제가 없으면 종료한다
- #439 2단계(ES 를 모니터링 서버로 이전)는 하지 않기로 했다 (12-26). ES 는 prod 에 그대로 둔다
- 운영 DB 터널은 이 서버 대신 prod EC2 를 거친다. RDS `host_cache_size=0` 으로 접속 실패에 따른 IP 차단을 꺼서 10-17 같은 차단이 생기지 않는다
