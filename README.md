# 🎯 Liar MCA Service

**Multi-Channel Agent (MCA) 기반의 Liar 서비스**

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/projects/jdk/21/)
[![Spring Boot 3.2.0](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Gradle](https://img.shields.io/badge/Gradle-8.14.3-blue.svg)](https://gradle.org/)
[![AWS ECS](https://img.shields.io/badge/AWS-ECS-orange.svg)](https://aws.amazon.com/ecs/)
[![Docker](https://img.shields.io/badge/Docker-Container-blue.svg)](https://www.docker.com/)

## 📋 목차

- [프로젝트 개요](#-프로젝트-개요)
- [기술 스택](#-기술-스택)
- [프로젝트 구조](#-프로젝트-구조)
- [빠른 시작](#-빠른-시작)
- [API 문서](#-api-문서)
- [배포](#-배포)
- [개발 가이드](#-개발-가이드)
---

## 🎯 프로젝트 개요

Liar365의 회원, 사건 관리에 대한 백엔드 핵심 기능을 제공합니다.

### 주요 기능
- 🔐 **사용자 인증/인가** (JWT 기반)
- 📊 **인시던트 관리** 시스템
- 🔄 **멀티 채널 지원** (REST API)
- 📈 **실시간 모니터링** (Actuator)
- 📝 **API 문서화** (Swagger/OpenAPI)
---

## 🛠️ 기술 스택

### Backend
- **Java 21** - LTS 버전 사용
- **Spring Boot 3.2.0** - 최신 스프링 프레임워크
- **Spring Security** - 보안 및 인증
- **Spring Data JPA** - 데이터 영속성
- **JWT** - 토큰 기반 인증
- **Gradle 8.14.3** - 빌드 도구

### Database & Cache
- **PostgreSQL** - 메인 데이터베이스 (RDS)
- **Redis** - 캐싱 및 세션 관리

### Cloud & DevOps
- **AWS ECS Fargate** - 컨테이너 오케스트레이션
- **AWS ECR** - 컨테이너 레지스트리
- **AWS Application Load Balancer** - 로드 밸런싱
- **Docker** - 컨테이너화
- **GitHub Actions** - CI/CD 파이프라인

### Monitoring & Documentation
- **Spring Boot Actuator** - 애플리케이션 메트릭
- **AWS CloudWatch** - 로그 및 모니터링
- **Swagger/OpenAPI 3** - API 문서화

---

## 🏗️ 프로젝트 구조

```
liar_new/
├── 📁 service-app/              # 메인 웹 애플리케이션
│   ├── 📁 src/main/java/com/liar/mca/
│   │   ├── 📁 domain/
│   │   │   ├── 📁 auth/         # 인증/인가 도메인
│   │   │   │   ├── 📁 controller/
│   │   │   │   ├── 📁 service/
│   │   │   │   └── 📁 dto/
│   │   │   └── 📁 incident/     # 인시던트 관리 도메인
│   │   │       ├── 📁 controller/
│   │   │       ├── 📁 service/
│   │   │       └── 📁 dto/
│   │   └── ServiceAppApplication.java
│   └── 📁 src/main/resources/
│       ├── application.yml
│       ├── application-prod.yml
│       └── application-local.yml
├── 📁 core/                     # 공통 핵심 기능
├── 📁 domain/                   # 도메인 모듈들
│   ├── 📁 rds-core/            # RDS 핵심 기능
│   ├── 📁 rds-domain/          # RDS 도메인 엔티티
│   ├── 📁 redis-core/          # Redis 핵심 기능
│   └── 📁 redis-domain/        # Redis 도메인 엔티티
├── 📁 clients/                  # 외부 클라이언트
│   └── 📁 liar-mca-s3-client/  # S3 클라이언트
├── 📁 deploy/                   # 배포 관련 파일
│   └── 📁 docker/
│       └── DockerFile-service-api
├── 📁 .github/workflows/        # GitHub Actions
│   └── deploy-service-api.yml
└── 📁 0_local-env/             # 로컬 개발 환경
```

### 모듈 설명
- **service-app**: Spring Boot 메인 애플리케이션
- **core**: 공통 기능 및 유틸리티
- **domain**: 비즈니스 도메인별 모듈 (RDS, Redis)
- **clients**: 외부 서비스 연동 클라이언트

---

## 🚀 빠른 시작

### 사전 요구사항
- Java 21+
- Docker & Docker Compose
- Git

### 1. 프로젝트 클론
```bash
git clone https://github.com/lira-ai24/liar365.git
cd liar365
```

### 2. 로컬 환경 설정
```bash
# 로컬 개발 환경 실행 (Docker Compose)
cd 0_local-env
docker-compose up -d

# 데이터베이스 및 Redis 실행 확인
docker-compose ps
```

### 3. 애플리케이션 빌드 및 실행
```bash
# 의존성 설치 및 빌드
./gradlew clean build

# Spring Boot 애플리케이션 실행
./gradlew :service-app:bootRun

# 또는 JAR 파일로 실행
java -jar service-app/build/libs/service-app-0.0.1-SNAPSHOT.jar
```

### 4. 애플리케이션 접속 확인
```bash
# 헬스 체크
curl http://localhost:8080/actuator/health

# 응답 예시
{"status":"UP"}
```

---

## 📚 API 문서

### Swagger UI
애플리케이션 실행 후 다음 URL에서 API 문서를 확인할 수 있습니다:

**🌐 Swagger UI**: http://localhost:8080/swagger-ui/index.html

**📄 OpenAPI Spec**: http://localhost:8080/v3/api-docs


---

## 🚀 배포

### 자동 배포 (GitHub Actions)
프로덕션 배포는 GitHub Actions를 통해 자동화되어 있습니다.

#### 배포 트리거
```bash
# 새 버전 태그 생성 및 푸시
git tag service-api-v1.0.0
git push origin service-api-v1.0.0
```

#### 배포 프로세스
1. **Gradle 빌드** - 애플리케이션 빌드 및 테스트
2. **Docker 이미지 생성** - 멀티 스테이지 빌드
3. **ECR 푸시** - AWS ECR에 이미지 업로드
4. **ECS 배포** - AWS ECS에 롤링 업데이트

#### 배포 환경
- **Platform**: AWS ECS Fargate
- **Load Balancer**: Application Load Balancer
- **Auto Scaling**: CPU/Memory 기반
- **Database**: AWS RDS PostgreSQL
- **Cache**: AWS ElastiCache Redis

### 수동 배포 (Docker)
```bash
# Docker 이미지 빌드
docker build -f deploy/docker/DockerFile-service-api -t liar/service-api .

# 컨테이너 실행
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DATABASE_URL=jdbc:postgresql://your-db-host:5432/liardb \
  liar/service-api
```

### 배포 상태 확인
- **GitHub Actions**: https://github.com/lira-ai24/liar365/actions
- **AWS ECS Console**: ECS 서비스 및 태스크 상태
- **Health Check**: `https://your-domain.com/actuator/health`

---

## 💻 개발 가이드

### 개발 환경 설정
```bash
# JDK 21 설치 확인
java -version

# IDE 설정 (IntelliJ IDEA 권장)
# - Project SDK: Java 21
# - Build tool: Gradle
# - Annotation Processing 활성화 (Lombok)
```

### 코딩 컨벤션
- **Java Code Style**: Google Java Style Guide
- **Package Structure**: Domain-Driven Design 적용
- **Naming Convention**:
  - Controller: `~Controller`
  - Service: `~Service`
  - Repository: `~Repository`
  - DTO: `~RequestDto`, `~ResponseDto`

### 데이터베이스 마이그레이션
```bash
# 개발 환경 데이터베이스 초기화
# (Docker Compose 환경에서)
docker-compose down -v
docker-compose up -d
```

### 환경별 설정
- **Local**: `application-local.yml`
- **Development**: `application-dev.yml`
- **Production**: `application-prod.yml`

---