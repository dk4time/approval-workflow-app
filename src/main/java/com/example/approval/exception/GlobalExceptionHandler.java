package com.example.approval.exception;
import com.example.approval.dto.common.ApiErrorResponse; import jakarta.servlet.http.HttpServletRequest; import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*; import org.springframework.http.converter.HttpMessageNotReadableException; import java.time.Instant; import java.util.*;
@RestControllerAdvice public class GlobalExceptionHandler {
@ExceptionHandler(ResourceNotFoundException.class) ResponseEntity<ApiErrorResponse> notFound(Exception e,HttpServletRequest r){return response(HttpStatus.NOT_FOUND,e.getMessage(),r,Map.of());}
@ExceptionHandler(ForbiddenException.class) ResponseEntity<ApiErrorResponse> forbidden(Exception e,HttpServletRequest r){return response(HttpStatus.FORBIDDEN,e.getMessage(),r,Map.of());}
@ExceptionHandler({BadRequestException.class,IllegalArgumentException.class,HttpMessageNotReadableException.class}) ResponseEntity<ApiErrorResponse> bad(Exception e,HttpServletRequest r){return response(HttpStatus.BAD_REQUEST,e.getMessage(),r,Map.of());}
@ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException e,HttpServletRequest r){Map<String,String> m=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(x->m.put(x.getField(),x.getDefaultMessage()));return response(HttpStatus.BAD_REQUEST,"Validation failed",r,m);}
@ExceptionHandler(Exception.class) ResponseEntity<ApiErrorResponse> other(Exception e,HttpServletRequest r){return response(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected server error",r,Map.of());}
private ResponseEntity<ApiErrorResponse> response(HttpStatus s,String m,HttpServletRequest r,Map<String,String> errors){return ResponseEntity.status(s).body(new ApiErrorResponse(false,m,s.value(),r.getRequestURI(),Instant.now(),errors));}
}
