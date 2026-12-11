package mtit.project.mini_upwork.exception;

import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import mtit.project.mini_upwork.common.web.response.ResponseAPI;
import mtit.project.mini_upwork.common.web.response.ErrorObject;

import java.util.Objects;


@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(AuthenticationFailedException.class)
    public ResponseEntity<ResponseAPI<?>> handlingAuthenticationFailedException(AuthenticationFailedException exception) {
        var response = ResponseAPI.<ErrorObject>builder()
                .code(ResponseCode.AUTHENTICATION_FAILED.getCode())
                .message(ResponseCode.AUTHENTICATION_FAILED.getMessage())
                .status(false)
                .data(new ErrorObject(exception.getMessage()))
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(DuplicateDataException.class)
    public ResponseEntity<ResponseAPI<?>> handlingDuplicateDataException(DuplicateDataException exception) {
        var response = ResponseAPI.<ErrorObject>builder()
                .code(ResponseCode.DUPLICATE_DATA.getCode())
                .message(ResponseCode.DUPLICATE_DATA.getMessage())
                .status(false)
                .data(new ErrorObject(exception.getMessage()))
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MissingFieldException.class)
    public ResponseEntity<ResponseAPI<?>> handlingMissingFieldException(MissingFieldException exception) {
        var response = ResponseAPI.<ErrorObject>builder()
                .code(ResponseCode.MISSING_FIELD.getCode())
                .message(ResponseCode.MISSING_FIELD.getMessage())
                .status(false)
                .data(new ErrorObject(exception.getMessage()))
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseAPI<?>> handlingException(Exception exception) {
        var response = ResponseAPI.<ErrorObject>builder()
                .code(ResponseCode.ERROR.getCode())
                .message(ResponseCode.ERROR.getMessage())
                .status(false)
                .data(new ErrorObject(exception.getMessage()))
                .stackTrace(exception.getStackTrace())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseAPI<?>> handlingMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        exception.getBindingResult().getFieldErrors().forEach(System.out::println);
        var response = ResponseAPI.<ErrorObject>builder()
                .code(ResponseCode.VALIDATE_FAILED.getCode())
                .message(ResponseCode.VALIDATE_FAILED.getMessage())
                .status(false)
                .data(new ErrorObject(Objects.requireNonNull(exception.getBindingResult().getFieldError()).getDefaultMessage()))
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(ValidationFailedException.class)
    public ResponseEntity<ResponseAPI<?>> handlingValidationFailedException(ValidationFailedException exception) {
        var response = ResponseAPI.<ErrorObject>builder()
                .code(ResponseCode.VALIDATE_FAILED.getCode())
                .message(ResponseCode.VALIDATE_FAILED.getMessage())
                .status(false)
                .data(new ErrorObject(exception.getMessage()))
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}