# AWS 배포 환경 및 CI/CD 가이드

## 📋 목차
1. [인프라 구조](#인프라-구조)
2. [ECS 서비스 설정](#ecs-서비스-설정)
3. [CI/CD 파이프라인](#cicd-파이프라인)
4. [배포 방식](#배포-방식)
5. [운영 가이드](#운영-가이드)
6. [트러블슈팅](#트러블슈팅)

---

## 🏗️ 인프라 구조

### AWS 계정 정보
- **계정 ID**: `594755788480`
- **리전**: `ap-northeast-2` (서울)
- **환경**: Production

### 주요 서비스 구성

#### 1. ECR (Elastic Container Registry)
```
Repository: liar/prod/service-api
URI: 594755788480.dkr.ecr.ap-northeast-2.amazonaws.com/liar/prod/service-api
```

#### 2. ECS (Elastic Container Service)
```
Cluster: liar-prod-service-api
Service: liar-service-task → liar-prod-app-service (변경예정)
Task Definition: liar-service-task
```

#### 3. 네트워크 구성
```
VPC Configuration:
- Subnets:
  - subnet-0186624dc8686ff7e
  - subnet-0d79cc22fbf2ce76a
- Security Group: sg-035bc2d3ff4765310
- Public IP: ENABLED
```

---

## ⚙️ ECS 서비스 설정

### Task Definition 스펙
```yaml
CPU: 1024 (1 vCPU)
Memory: 3072 MB (3 GB)
Launch Type: Fargate
Container Port: 8080
Protocol: HTTP
```

### 환경 변수
```bash
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=prod
```

### 배포 설정 (Rolling Update)
```yaml
Deployment Configuration:
  Maximum Percent: 200%          # 최대 200%까지 스케일 업 가능
  Minimum Healthy Percent: 100%  # 최소 100% 유지 (무중단 배포)

Circuit Breaker:
  Enable: true                   # 배포 실패 시 자동 감지
  Rollback: true                 # 실패 시 이전 버전으로 자동 롤백
```

### 롤링 배포 방식 상세
1. **새 태스크 시작**: 새 버전 태스크를 기존 태스크와 병렬로 시작
2. **헬스 체크**: 새 태스크가 정상 상태가 될 때까지 대기
3. **트래픽 전환**: 새 태스크가 준비되면 기존 태스크 종료
4. **완료**: 모든 태스크가 새 버전으로 교체 완료

**장점**: 무중단 배포, 빠른 롤백 가능, 점진적 배포

---

## 🔄 CI/CD 파이프라인

### GitHub Actions Workflow
**파일**: `.github/workflows/deploy-service-api.yml`

### 트리거 조건
```yaml
on:
  push:
    tags:
      - 'service-api-v[0-9]+.[0-9]+.[0-9]+*'
```
**예시**: `service-api-v1.0.0`, `service-api-v2.1.3`

### 파이프라인 단계

#### 1. 빌드 단계
```bash
# Gradle 빌드
./gradlew clean build -x test

# Docker 이미지 빌드
docker build -f deploy/docker/DockerFile-service-api -t IMAGE_TAG .
```

#### 2. ECR 푸시
```bash
# 두 개의 태그로 푸시
- 버전 태그: service-api-v1.0.0 → 1.0.0
- latest 태그: 항상 최신 버전
```

#### 3. ECS 배포
```bash
# Task Definition 업데이트
aws ecs describe-task-definition --task-definition liar-service-task

# 새 이미지로 컨테이너 정의 업데이트
# ECS 서비스 업데이트 및 배포 대기
```
---

## 🚀 배포 방식

### 1. 태그 기반 배포
```bash
# 새 버전 태그 생성 및 푸시
git tag service-api-v1.0.0
git push origin service-api-v1.0.0
```

### 2. 자동 배포 프로세스
1. **GitHub Actions 트리거**
2. **애플리케이션 빌드** (~2분)
3. **Docker 이미지 생성** (~3분)
4. **ECR 푸시** (~2분)
5. **ECS 배포** (~5분)
6. **배포 완료 대기** (~3분)

**총 소요시간**: 약 15분

### 3. 배포 상태 확인
```bash
# ECS 서비스 상태=
aws ecs describe-services --cluster liar-prod-service-api --services liar-prod-app-service

# 실행 중인 태스크
aws ecs list-tasks --cluster liar-prod-service-api --service-name liar-prod-app-service

# 배포 이력
aws ecs describe-services --cluster liar-prod-service-api --services liar-prod-app-service --query 'services[0].deployments'
```

---

## 🛠️ 운영 가이드

### 일상적인 배포
1. **개발 완료 후 prod 브랜치에 머지**
2. **버전 태그 생성**:
   ```bash
   git tag service-api-v1.2.3
   git push origin service-api-v1.2.3
   ```
3. **GitHub Actions에서 배포 진행 상황 모니터링**
4. **배포 완료 후 서비스 정상 동작 확인**

### 긴급 롤백
```bash
# 이전 버전 태그로 새 태그 생성
git tag service-api-v1.2.4 service-api-v1.2.2
git push origin service-api-v1.2.4
```

### 스케일링
```bash
# 서비스 스케일 조정
aws ecs update-service \
  --cluster liar-prod-service-api \
  --service liar-prod-app-service \
  --desired-count 3
```

### 로그 확인
```bash
# CloudWatch Logs
aws logs describe-log-groups --log-group-name-prefix "/ecs/liar-service-task"

# 최근 로그 스트림
aws logs describe-log-streams \
  --log-group-name "/ecs/liar-service-task" \
  --order-by LastEventTime --descending
```

---

## 🔧 트러블슈팅

### 일반적인 문제들

#### 1. 배포 실패
**증상**: GitHub Actions에서 ECS 배포 단계 실패
**해결**:
```bash
# Task Definition 확인
aws ecs describe-task-definition --task-definition liar-service-task

# 서비스 이벤트 확인
aws ecs describe-services --cluster liar-prod-service-api --services liar-prod-app-service \
  --query 'services[0].events'
```

#### 2. 컨테이너 시작 실패
**증상**: 새 태스크가 RUNNING 상태가 되지 않음
**해결**:
```bash
# 태스크 상세 정보 확인
aws ecs describe-tasks --cluster liar-prod-service-api --tasks TASK_ARN

# 컨테이너 로그 확인
aws logs get-log-events --log-group-name "/ecs/liar-service-task" --log-stream-name LOG_STREAM_NAME
```

#### 3. 헬스 체크 실패
**증상**: 태스크는 실행되지만 헬스 체크 실패
**확인 사항**:
- 포트 8080이 올바르게 바인딩되었는지
- 애플리케이션이 정상적으로 시작되었는지
- 보안 그룹에서 포트 8080이 허용되었는지

#### 4. GitHub Actions 실패
**일반적인 오류들**:
- **AWS 권한 부족**: Secrets 확인
- **Docker 빌드 실패**: Dockerfile 및 소스 코드 확인
- **ECR 푸시 실패**: ECR 저장소 권한 확인
- **ECS 배포 실패**: Task Definition 호환성 확인

### 모니터링 도구
1. **GitHub Actions**: 배포 파이프라인 상태
2. **ECS Console**: 서비스 및 태스크 상태
3. **CloudWatch**: 애플리케이션 로그 및 메트릭
4. **ECR Console**: 이미지 저장소 및 태그

---

## 📊 배포 메트릭

### 성능 지표
- **빌드 시간**: ~2분
- **이미지 생성**: ~3분
- **배포 시간**: ~5분
- **총 파이프라인 시간**: ~15분
- **다운타임**: 0분 (무중단 배포)

### 리소스 사용량
- **CPU**: 1 vCPU
- **메모리**: 3GB
- **스토리지**: 20GB (임시)
- **네트워크**: 퍼블릭 IP 할당

---

* **마지막 업데이트**: 2025-09-23
* **버전**: 1.0