package com.liar.mca.domain.incident.service;

import com.liar.mca.domain.IncidentFile;
import com.liar.mca.domain.IncidentReportFile;
import com.liar.mca.domain.incident.dto.IncidentResponseDto;
import com.liar.mca.dto.ComFileDto;
import com.liar.mca.enums.S3FIlePathType;
import com.liar.mca.global.service.FileService;
import com.liar.mca.service.IncidentFileDomainService;
import com.liar.mca.service.IncidentReportDomainService;
import com.liar.mca.service.IncidentReportFileDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IncidentFileService {
    private final IncidentFileDomainService incidentFileDomainService;
    private final IncidentReportFileDomainService incidentReportFileDomainService;
    private final FileService fileService;
    private final IncidentReportDomainService incidentReportDomainService;

    public List<IncidentFile> getCaseFilesByIds(List<Long> ids) {
        return incidentFileDomainService.findAllByIdxIn(ids);
    }

    @Transactional
    public List<IncidentResponseDto.FileUploadDto> saveIncidentFile(MultipartFile[] files) {
        // 1. 입력 검증
        if (files == null || files.length == 0) {
            return Collections.emptyList();
        }

        // 2. S3 파일 업로드
        List<ComFileDto> uploadedFiles = fileService.uploadS3File(
                S3FIlePathType.CASE_FILE.getPath(), files);

        // 3. DTO를 Entity로 변환 (Stream API 활용)
        List<IncidentFile> incidentFiles = uploadedFiles.stream()
                .map(this::convertToIncidentFile)
                .collect(Collectors.toList());

        // 4. 일괄 저장
        List<IncidentFile> savedEntities = incidentFileDomainService.saveAll(incidentFiles);

        // 5. 응답 DTO로 변환
        return savedEntities.stream()
                .map(this::convertToFileUploadDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<IncidentResponseDto.FileUploadDto> saveReportFile(MultipartFile[] files) {
        // 1. 입력 검증
        if (files == null || files.length == 0) {
            return Collections.emptyList();
        }

        // 2. S3 파일 업로드
        List<ComFileDto> uploadedFiles = fileService.uploadS3File(
                S3FIlePathType.CASE_FILE.getPath(), files);

        // 3. DTO를 Entity로 변환 (Stream API 활용)
        List<IncidentReportFile> incidentReportFiles = uploadedFiles.stream()
                .map(this::convertToIncidentReportFile)
                .collect(Collectors.toList());

        // 4. 일괄 저장
        List<IncidentReportFile> savedEntities = incidentReportFileDomainService.saveAll(incidentReportFiles);

        // 5. 응답 DTO로 변환
        return savedEntities.stream()
                .map(this::convertReportFileToUploadDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<IncidentFile> deleteCaseFile(Long incidentIdx) {
        List<IncidentFile> incidentFiles = incidentFileDomainService.findAllByIncidentIdx(incidentIdx);

        List<IncidentFile> filesToDelete = incidentFiles.stream()
                .filter(file -> !file.getIsDeleted())
                .toList();

        filesToDelete.forEach(IncidentFile::delete);

        return filesToDelete;
    }

    /**
     * ComFileDto를 IncidentFile Entity로 변환
     */
    private IncidentFile convertToIncidentFile(ComFileDto comFileDto) {
        IncidentFile incidentFile = IncidentFile.builder()
                .isUsed(false)
                .build();
        incidentFile.fromFileDto(comFileDto);
        return incidentFile;
    }

    /**
     * IncidentFile Entity를 FileUploadDto로 변환
     */
    private IncidentResponseDto.FileUploadDto convertToFileUploadDto(IncidentFile incidentFile) {
        return IncidentResponseDto.FileUploadDto.builder()
                .fileIdx(incidentFile.getIdx())
                .fileOriginalName(incidentFile.getOriginFileName())
                .build();
    }

    /**
     * ComFileDto를 IncidentReportFile Entity로 변환
     */
    private IncidentReportFile convertToIncidentReportFile(ComFileDto comFileDto) {
        IncidentReportFile incidentReportFile = IncidentReportFile.builder()
                .isUsed(false)
                .build();
        incidentReportFile.fromFileDto(comFileDto);
        return incidentReportFile;
    }

    /**
     * IncidentReportFile Entity를 FileUploadDto로 변환
     */
    private IncidentResponseDto.FileUploadDto convertReportFileToUploadDto(IncidentReportFile incidentReportFile) {
        return IncidentResponseDto.FileUploadDto.builder()
                .fileIdx(incidentReportFile.getIdx())
                .fileOriginalName(incidentReportFile.getOriginFileName())
                .build();
    }
}
