package com.meterguard.common.exception;

import com.meterguard.tenant.exception.DuplicateTenantSlugException;
import com.meterguard.tenant.exception.InvalidTenantStateException;
import com.meterguard.tenant.exception.TenantNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.dialect.lock.OptimisticEntityLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(TenantNotFoundException.class)
    public ProblemDetail handleTenantNotFound(TenantNotFoundException ex){

        return buildProblem(
                HttpStatus.NOT_FOUND,
                "TENANT_NOT_FOUND",
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicateTenantSlugException.class)
    public ProblemDetail handleDuplicateTenantSlug(DuplicateTenantSlugException ex){
        return buildProblem(
                HttpStatus.CONFLICT,
                "DUPLICATE_TENANT_SLUG",
                ex.getMessage()
        );
    }

    @ExceptionHandler(InvalidTenantStateException.class)
    public ProblemDetail handleInvalidTenantState(
            InvalidTenantStateException ex) {

        return buildProblem(
                HttpStatus.CONFLICT,
                "INVALID_TENANT_STATE",
                ex.getMessage()
        );
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ProblemDetail handleInvalidRequest(
            InvalidRequestException ex) {

        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "INVALID_REQUEST",
                ex.getMessage()
        );
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLocking(OptimisticLockingFailureException ex){

        // Another transaction modified the record after we loaded it.
        // The client should fetch the latest state before retrying.
        return buildProblem(
                HttpStatus.CONFLICT,
                "CONCURRENT_MODIFICATION",
                "The resource was modified by another request. Please fetch the latest version and retry"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException ex){

        // The existence check alone cannot prevent two concurrent
        // requests from registering the same tenant slug.
        Throwable cause = ex;

        while(cause!=null){
            if(cause instanceof
                    org.hibernate.exception.ConstraintViolationException violation
                    && "uk_tenants_slug".equals(
                            violation.getConstraintName())){
                return buildProblem(
                        HttpStatus.CONFLICT,
                        "DUPLICATE_TENANT_SLUG",
                        "A tenant with this slug already exists."
                );
            }
            cause = cause.getCause();
        }
        // Unknown constraint violations may indicate a programming
        // error. Never expose raw SQL or database details to clients.
        log.error("Unexpected database constraint violation", ex);

        return buildProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "An unexpected error occurred."
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request){

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        ProblemDetail problem = buildProblem(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED",
                "Request validation failed"
        );
        problem.setProperty("errors",errors);
        return handleExceptionInternal(ex,problem,headers,status,request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex){
        // Keep the full stack trace in server logs for debugging,
        // while returning a safe message to the API consumer.
        log.error("Unhandled application exception",ex);
        return buildProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "An unexpected error occurred."
        );
    }

    private ProblemDetail buildProblem(HttpStatus status, String code, String detail){
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status,detail);
        problem.setProperty("code",code);
        return problem;
    }
}
