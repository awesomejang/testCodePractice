-- 회원 관리 테이블
CREATE TABLE members (
     idx BIGSERIAL PRIMARY KEY,
     email VARCHAR(255) NOT NULL UNIQUE,
     password VARCHAR(255) NOT NULL,
     name VARCHAR(255) NOT NULL,
     status VARCHAR(31) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
     role VARCHAR(31) NOT NULL CHECK (role IN ('CLIENT', 'INVESTIGATOR', 'ADMIN')),
     is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
     deleted_at TIMESTAMP,
     created_by BIGINT,
     updated_by BIGINT,
     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE members IS '회원 관리 (의뢰인, 조사관, 관리자)';

-- members 테이블 컬럼 코멘트
COMMENT ON COLUMN members.idx IS '회원 고유번호';
COMMENT ON COLUMN members.email IS '이메일 (로그인 ID)';
COMMENT ON COLUMN members.password IS '암호화된 비밀번호';
COMMENT ON COLUMN members.name IS '회원 이름';
COMMENT ON COLUMN members.status IS '회원 상태 (ACTIVE: 활성, INACTIVE: 정지)';
COMMENT ON COLUMN members.role IS '회원 역할 (CLIENT: 의뢰인, INVESTIGATOR: 조사관, ADMIN: 관리자)';
COMMENT ON COLUMN members.is_deleted IS '논리적 삭제 여부';
COMMENT ON COLUMN members.deleted_at IS '삭제된 시간';
COMMENT ON COLUMN members.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN members.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN members.created_at IS '생성일시';
COMMENT ON COLUMN members.updated_at IS '수정일시';

CREATE INDEX idx_members_email ON members (email);
CREATE INDEX idx_members_name ON members (name);

-- 2. 전문분야 테이블
CREATE TABLE specialties (
     idx BIGSERIAL PRIMARY KEY,
     name VARCHAR(255) NOT NULL,
     description TEXT,
     is_active BOOLEAN NOT NULL DEFAULT TRUE,
     is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
     deleted_at TIMESTAMP,
     created_by BIGINT,
     updated_by BIGINT,
     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE specialties IS '전문 분야 관리 (조사관 전문분야 분류)';

-- specialties 테이블 컬럼 코멘트
COMMENT ON COLUMN specialties.idx IS '전문분야 고유번호';
COMMENT ON COLUMN specialties.name IS '전문분야명';
COMMENT ON COLUMN specialties.description IS '전문분야 설명';
COMMENT ON COLUMN specialties.is_active IS '활성화 여부';
COMMENT ON COLUMN specialties.is_deleted IS '논리적 삭제 여부';
COMMENT ON COLUMN specialties.deleted_at IS '삭제된 시간';
COMMENT ON COLUMN specialties.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN specialties.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN specialties.created_at IS '생성일시';
COMMENT ON COLUMN specialties.updated_at IS '수정일시';

CREATE INDEX idx_specialties_name ON specialties (name);

-- 3. 조사관 프로필 테이블
CREATE TABLE investigator_profiles (
   idx BIGSERIAL PRIMARY KEY,
   member_idx BIGINT NOT NULL,
   region TEXT,
   status VARCHAR(31) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
   created_by BIGINT,
   updated_by BIGINT,
   created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE investigator_profiles IS '조사관 프로필 정보 (활동지역, 상태 등)';

-- investigator_profiles 테이블 컬럼 코멘트
COMMENT ON COLUMN investigator_profiles.idx IS '조사관 프로필 고유번호';
COMMENT ON COLUMN investigator_profiles.member_idx IS '조사관 회원 고유번호';
COMMENT ON COLUMN investigator_profiles.region IS '주요 활동 지역';
COMMENT ON COLUMN investigator_profiles.status IS '조사관 활동 상태 (ACTIVE: 활성, INACTIVE: 비활성)';
COMMENT ON COLUMN investigator_profiles.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN investigator_profiles.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN investigator_profiles.created_at IS '생성일시';
COMMENT ON COLUMN investigator_profiles.updated_at IS '수정일시';

CREATE INDEX idx_investigator_profiles_region ON investigator_profiles (region);
CREATE INDEX idx_investigator_profiles_member_idx ON investigator_profiles (member_idx);

-- 4. 조사관 전문분야 매핑 테이블
CREATE TABLE investigator_specialties (
      idx BIGSERIAL PRIMARY KEY,
      investigator_idx BIGINT NOT NULL,
      specialty_idx BIGINT NOT NULL,
      is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
      deleted_at TIMESTAMP,
      created_by BIGINT,
      updated_by BIGINT,
      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
      updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE investigator_specialties IS '조사관과 전문분야 매핑 테이블';

-- investigator_specialties 테이블 컬럼 코멘트
COMMENT ON COLUMN investigator_specialties.idx IS '조사관 전문분야 매핑 고유번호';
COMMENT ON COLUMN investigator_specialties.investigator_idx IS '조사관 회원 고유번호';
COMMENT ON COLUMN investigator_specialties.specialty_idx IS '전문분야 고유번호';
COMMENT ON COLUMN investigator_specialties.is_deleted IS '논리적 삭제 여부';
COMMENT ON COLUMN investigator_specialties.deleted_at IS '삭제된 시간';
COMMENT ON COLUMN investigator_specialties.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN investigator_specialties.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN investigator_specialties.created_at IS '생성일시';
COMMENT ON COLUMN investigator_specialties.updated_at IS '수정일시';

CREATE INDEX idx_investigator_specialties_investigator_idx ON investigator_specialties (investigator_idx);
CREATE INDEX idx_investigator_specialties_specialty_idx ON investigator_specialties (specialty_idx);

-- 5. 사건 테이블
CREATE TABLE incidents (
   idx BIGSERIAL PRIMARY KEY,
   title VARCHAR(1000) NOT NULL,
   content TEXT,
   status VARCHAR(31) NOT NULL CHECK (status IN ('PENDING', 'ASSIGNED', 'INVESTIGATOR_ACCEPTED', 'BOTH_ACCEPTED',
                                                 'IN_PROGRESS', 'COMPLETED', 'CANCELED')),
   client_idx BIGINT NOT NULL,
   investigator_idx BIGINT,
   is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
   deleted_at TIMESTAMP,
   created_by BIGINT,
   updated_by BIGINT,
   created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE incidents IS '사건 관리 (의뢰인이 등록하는 조사 요청)';

-- incidents 테이블 컬럼 코멘트
COMMENT ON COLUMN incidents.idx IS '사건 고유번호';
COMMENT ON COLUMN incidents.title IS '사건 제목';
COMMENT ON COLUMN incidents.content IS '사건 내용/설명';
COMMENT ON COLUMN incidents.status IS '사건 진행 상태 (PENDING: 대기, ASSIGNED: 조사관지정됨,
  INVESTIGATOR_ACCEPTED: 조사관수락, BOTH_ACCEPTED: 양쪽수락완료, IN_PROGRESS: 조사진행중, COMPLETED: 종료/보고완료,
   CANCELED: 진행취소)';
COMMENT ON COLUMN incidents.client_idx IS '의뢰인 회원 고유번호';
COMMENT ON COLUMN incidents.investigator_idx IS '할당된 조사관 회원 고유번호';
COMMENT ON COLUMN incidents.is_deleted IS '논리적 삭제 여부';
COMMENT ON COLUMN incidents.deleted_at IS '삭제된 시간';
COMMENT ON COLUMN incidents.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN incidents.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN incidents.created_at IS '생성일시';
COMMENT ON COLUMN incidents.updated_at IS '수정일시';

CREATE INDEX idx_incidents_status ON incidents (status);
CREATE INDEX idx_incidents_client_idx ON incidents (client_idx);

-- 6. 사건 수락 관리 테이블
CREATE TABLE incident_acceptances (
  idx BIGSERIAL PRIMARY KEY,
  incident_idx BIGINT NOT NULL,
  investigator_idx BIGINT NOT NULL,
  assigned_by_member_idx BIGINT NOT NULL,
  investigator_accepted BOOLEAN NOT NULL DEFAULT FALSE,
  investigator_accepted_at TIMESTAMP,
  client_accepted BOOLEAN NOT NULL DEFAULT FALSE,
  client_accepted_at TIMESTAMP,
  assigned_by VARCHAR(31) NOT NULL CHECK (assigned_by IN ('CLIENT', 'ADMIN')),
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE incident_acceptances IS '사건 수락 관리 (조사관-의뢰인 상호 수락 워크플로)';

-- incident_acceptances 테이블 컬럼 코멘트
COMMENT ON COLUMN incident_acceptances.idx IS '사건 수락 관리 고유번호';
COMMENT ON COLUMN incident_acceptances.incident_idx IS '사건 고유번호';
COMMENT ON COLUMN incident_acceptances.investigator_idx IS '조사관 회원 고유번호';
COMMENT ON COLUMN incident_acceptances.assigned_by_member_idx IS '할당한 회원 고유번호';
COMMENT ON COLUMN incident_acceptances.investigator_accepted IS '조사관 수락 여부';
COMMENT ON COLUMN incident_acceptances.investigator_accepted_at IS '조사관 수락 시간';
COMMENT ON COLUMN incident_acceptances.client_accepted IS '의뢰인 수락 여부';
COMMENT ON COLUMN incident_acceptances.client_accepted_at IS '의뢰인 수락 시간';
COMMENT ON COLUMN incident_acceptances.assigned_by IS '할당 주체 (CLIENT: 클라이언트, ADMIN: 관리자)';
COMMENT ON COLUMN incident_acceptances.is_active IS '활성 할당 여부';
COMMENT ON COLUMN incident_acceptances.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN incident_acceptances.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN incident_acceptances.created_at IS '생성일시';
COMMENT ON COLUMN incident_acceptances.updated_at IS '수정일시';

CREATE INDEX idx_incident_acceptances_incident_idx ON incident_acceptances (incident_idx);
CREATE INDEX idx_incident_acceptances_investigator_idx ON incident_acceptances (investigator_idx);

-- 7. 보고서 테이블
CREATE TABLE incident_reports (
  idx BIGSERIAL PRIMARY KEY,
  incident_idx BIGINT,
  investigator_idx BIGINT,
  report_type VARCHAR(31) NOT NULL CHECK (report_type IN ('PROGRESS', 'FINAL')),
  title VARCHAR(1000) NOT NULL,
  content TEXT,
  is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
  deleted_at TIMESTAMP,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE incident_reports IS '조사관 보고서 (중간/최종 보고서)';

-- incident_reports 테이블 컬럼 코멘트
COMMENT ON COLUMN incident_reports.idx IS '보고서 고유번호';
COMMENT ON COLUMN incident_reports.incident_idx IS '사건 고유번호';
COMMENT ON COLUMN incident_reports.investigator_idx IS '조사관 회원 고유번호';
COMMENT ON COLUMN incident_reports.report_type IS '보고서 타입 (PROGRESS: 중간보고서, FINAL: 최종보고서)';
COMMENT ON COLUMN incident_reports.title IS '보고서 제목';
COMMENT ON COLUMN incident_reports.content IS '보고서 내용';
COMMENT ON COLUMN incident_reports.is_deleted IS '논리적 삭제 여부';
COMMENT ON COLUMN incident_reports.deleted_at IS '삭제된 시간';
COMMENT ON COLUMN incident_reports.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN incident_reports.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN incident_reports.created_at IS '생성일시';
COMMENT ON COLUMN incident_reports.updated_at IS '수정일시';

CREATE INDEX idx_incident_reports_incident_idx ON incident_reports (incident_idx);
CREATE INDEX idx_incident_reports_investigator_idx ON incident_reports (investigator_idx);

-- 8. 사건 파일 테이블
CREATE TABLE incident_files (
    idx BIGSERIAL PRIMARY KEY,
    incident_idx BIGINT,
    s3_key VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    file_extension VARCHAR(31),
    content_type VARCHAR(127) NOT NULL,
    origin_file_name VARCHAR(2047) NOT NULL,
    is_used BOOLEAN NOT NULL,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE incident_files IS '사건 등록 시 첨부파일';
-- incident_files 테이블 컬럼 코멘트
COMMENT ON COLUMN incident_files.idx IS '사건 파일 고유번호';
COMMENT ON COLUMN incident_files.incident_idx IS '사건 고유번호';
COMMENT ON COLUMN incident_files.s3_key IS 'AWS S3 저장 키';
COMMENT ON COLUMN incident_files.file_size IS '파일 크기 (bytes)';
COMMENT ON COLUMN incident_files.file_extension IS '파일 확장자';
COMMENT ON COLUMN incident_files.content_type IS '파일 MIME 타입';
COMMENT ON COLUMN incident_files.origin_file_name IS '원본 파일명';
COMMENT ON COLUMN incident_files.is_used IS '사건에 실제 사용 여부';
COMMENT ON COLUMN incident_files.is_deleted IS '논리적 삭제 여부';
COMMENT ON COLUMN incident_files.deleted_at IS '삭제된 시간';
COMMENT ON COLUMN incident_files.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN incident_files.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN incident_files.created_at IS '생성일시';
COMMENT ON COLUMN incident_files.updated_at IS '수정일시';

CREATE INDEX idx_incident_files_incident_idx ON incident_files (incident_idx);

-- 9. 보고서 파일 테이블
CREATE TABLE incident_reports_files (
    idx BIGSERIAL PRIMARY KEY,
    incident_report_idx BIGINT NOT NULL,
    s3_key VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    file_extension VARCHAR(31),
    content_type VARCHAR(127) NOT NULL,
    origin_file_name VARCHAR(2047) NOT NULL,
    is_used BOOLEAN NOT NULL,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE incident_reports_files IS '보고서 첨부파일';

-- incident_reports_files 테이블 컬럼 코멘트
COMMENT ON COLUMN incident_reports_files.idx IS '보고서 파일 고유번호';
COMMENT ON COLUMN incident_reports_files.incident_report_idx IS '보고서 고유번호';
COMMENT ON COLUMN incident_reports_files.s3_key IS 'AWS S3 저장 키';
COMMENT ON COLUMN incident_reports_files.file_size IS '파일 크기 (bytes)';
COMMENT ON COLUMN incident_reports_files.file_extension IS '파일 확장자';
COMMENT ON COLUMN incident_reports_files.content_type IS '파일 MIME 타입';
COMMENT ON COLUMN incident_reports_files.origin_file_name IS '원본 파일명';
COMMENT ON COLUMN incident_reports_files.is_used IS '보고서에 실제 사용 여부';
COMMENT ON COLUMN incident_reports_files.is_deleted IS '논리적 삭제 여부';
COMMENT ON COLUMN incident_reports_files.deleted_at IS '삭제된 시간';
COMMENT ON COLUMN incident_reports_files.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN incident_reports_files.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN incident_reports_files.created_at IS '생성일시';
COMMENT ON COLUMN incident_reports_files.updated_at IS '수정일시';

CREATE INDEX idx_incident_reports_files_incident_report_idx ON incident_reports_files (incident_report_idx);

-- 10. 조사관 프로필 파일 테이블
CREATE TABLE investigator_profiles_files (
     idx BIGSERIAL PRIMARY KEY,
     investigator_profile_idx BIGINT,
     s3_key VARCHAR(255) NOT NULL,
     file_size BIGINT NOT NULL,
     file_extension VARCHAR(31),
     content_type VARCHAR(127) NOT NULL,
     origin_file_name VARCHAR(2047) NOT NULL,
     is_used BOOLEAN NOT NULL DEFAULT FALSE,
     is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
     deleted_at TIMESTAMP,
     created_by BIGINT,
     updated_by BIGINT,
     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
-- investigator_profiles_files 테이블 컬럼 코멘트
COMMENT ON TABLE investigator_profiles_files IS '조사관 프로필 사진/파일';

COMMENT ON COLUMN investigator_profiles_files.idx IS '조사관 프로필 파일 고유번호';
COMMENT ON COLUMN investigator_profiles_files.investigator_profile_idx IS '조사관 프로필 고유번호';
COMMENT ON COLUMN investigator_profiles_files.s3_key IS 'AWS S3 저장 키';
COMMENT ON COLUMN investigator_profiles_files.file_size IS '파일 크기 (bytes)';
COMMENT ON COLUMN investigator_profiles_files.file_extension IS '파일 확장자';
COMMENT ON COLUMN investigator_profiles_files.content_type IS '파일 MIME 타입';
COMMENT ON COLUMN investigator_profiles_files.origin_file_name IS '원본 파일명';
COMMENT ON COLUMN investigator_profiles_files.is_used IS '프로필에 실제 사용 여부';
COMMENT ON COLUMN investigator_profiles_files.is_deleted IS '논리적 삭제 여부';
COMMENT ON COLUMN investigator_profiles_files.deleted_at IS '삭제된 시간';
COMMENT ON COLUMN investigator_profiles_files.created_by IS '생성자 회원 고유번호';
COMMENT ON COLUMN investigator_profiles_files.updated_by IS '수정자 회원 고유번호';
COMMENT ON COLUMN investigator_profiles_files.created_at IS '생성일시';
COMMENT ON COLUMN investigator_profiles_files.updated_at IS '수정일시';