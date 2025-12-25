package com.liar.mca.global.error;

import com.liar.mca.dto.ComResponseDto;
import com.liar.mca.dto.ComResultDto;
import com.liar.mca.exception.RestBadRequestException;
import com.liar.mca.exception.RestForbiddenException;
import com.liar.mca.exception.RestServerErrorException;
import com.liar.mca.utils.LogUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.logging.LogLevel;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class AppExceptionHandler {
    private final Environment env;

    private boolean isProd() {
        return env.getActiveProfiles()[0].equals("prod");
    }

    @ExceptionHandler(RestServerErrorException.class)
    public @ResponseBody ResponseEntity<ComResponseDto<ComResultDto>> handleRestServerErrorException(RestServerErrorException exception, HttpServletRequest request) {
        ComResultDto comResultDto = ComResultDto.of(ResponseCode.INTERNAL_SERVER_ERROR);
        ComResponseDto<ComResultDto> comResponseDto = ComResponseDto.<ComResultDto>builder()
                .result(comResultDto)
                .build();

        LogUtil.handlerCommonLogging(comResultDto, exception);

        return new ResponseEntity<>(comResponseDto, HttpStatusCode.valueOf(comResultDto.getStatus()));
    }

    @ExceptionHandler(RestBadRequestException.class)
    public @ResponseBody ResponseEntity<ComResponseDto<ComResultDto>> handleRestBadRequestException(RestBadRequestException exception, HttpServletRequest request) {
        ComResultDto comResultDto = ComResultDto.fail(exception.getMessage(), ResponseCode.BAD_REQUEST.getHttpStatus());
        ComResponseDto<ComResultDto> comResponseDto = ComResponseDto.<ComResultDto>builder()
                .result(comResultDto)
                .build();

        LogUtil.handlerCommonLogging(comResultDto, exception);
        return new ResponseEntity<>(comResponseDto, HttpStatusCode.valueOf(comResultDto.getStatus()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public @ResponseBody ResponseEntity<ComResponseDto<Map<String, Object>>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception) {
        ComResultDto resultDto = ComResultDto.fail(ResponseCode.BAD_REQUEST.getMessage(), ResponseCode.BAD_REQUEST.getHttpStatus());
        Map<String, Object> result;
//        if (!isProd()) {
            HashMap<String, Object> body = new HashMap<>();
            for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
                body.put(fieldError.getField(), fieldError.getDefaultMessage());
            }
            result = body;
//        }
        LogUtil.handlerCommonLogging(resultDto, exception);

        ComResponseDto<Map<String, Object>> responseBody = ComResponseDto.<Map<String, Object>>builder().result(resultDto).body(result).build();

        return new ResponseEntity<>(responseBody, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public @ResponseBody ResponseEntity<ComResponseDto<Map<String, Object>>> handlerMethodValidationExceptionException(
            HandlerMethodValidationException exception) {
        ComResultDto resultDto = ComResultDto.fail(ResponseCode.BAD_REQUEST.getMessage(), ResponseCode.BAD_REQUEST.getHttpStatus());


        Map<String, Object> errors = new HashMap<>();
        List<ParameterValidationResult> validationResults = exception.getAllValidationResults();

        for (ParameterValidationResult validationResult : validationResults) {
            validationResult.getResolvableErrors().forEach(error -> {
                DefaultMessageSourceResolvable argument = (DefaultMessageSourceResolvable) Objects.requireNonNull(error.getArguments())[0];
                String fieldName = argument.getDefaultMessage();

                if (fieldName == null || fieldName.isEmpty()) {
                    fieldName = "unknown";
                }

                errors.put(fieldName, error.getDefaultMessage());
            });
        }
        ComResponseDto<Map<String, Object>> responseBody = ComResponseDto.<Map<String, Object>>builder().result(resultDto).body(errors).build();
        LogUtil.handlerCommonLogging(resultDto, exception);

        return new ResponseEntity<>(responseBody, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public @ResponseBody ResponseEntity<ComResponseDto<Object>> handleAccessDeniedException(AccessDeniedException exception) {
        ComResultDto resultDto = ComResultDto.of(ResponseCode.FORBIDDEN);
        ComResponseDto<Object> comResponseDto = ComResponseDto.builder()
                .result(resultDto)
                .build();

        LogUtil.handlerCommonLogging(resultDto, exception);

        return new ResponseEntity<>(comResponseDto, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(RestForbiddenException.class)
    public @ResponseBody ResponseEntity<ComResponseDto<Object>> handleRestForbiddenException(RestForbiddenException exception) {
        String message = isProd() ? "접근이 거부되었습니다." : exception.getMessage();
        ComResultDto resultDto = ComResultDto.fail(message, ResponseCode.FORBIDDEN.getHttpStatus());
        ComResponseDto<Object> comResponseDto = ComResponseDto.builder()
                .result(resultDto)
                .build();
        LogUtil.handlerCommonLogging(resultDto, exception);

        return new ResponseEntity<>(comResponseDto, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public @ResponseBody ResponseEntity<ComResponseDto<Object>> handleException(Exception exception, HttpServletRequest request) {
        String message = isProd() ? "알 수 없는 에러가 발생했습니다." : exception.getMessage();
        ComResultDto comResultDto = ComResultDto.builder()
                .status(500)
                .message(message)
                .build();

        ComResponseDto<Object> comResponseDto = ComResponseDto
                .builder()
                .result(comResultDto)
                .build();
        LogUtil.handlerCommonLogging(comResultDto, exception);

        return new ResponseEntity<>(comResponseDto, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
