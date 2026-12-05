package com.alpha.customerservice.Exception;

import java.util.HashMap;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.alpha.customerservice.dto.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomerAlreadyExistException.class)
    public ResponseEntity<ResponseStructure<String>> handlingexception(
            CustomerAlreadyExistException ex) {

        ResponseStructure<String> rs = new ResponseStructure<>();

        rs.setStatusCode(HttpStatus.CONFLICT.value());
        rs.setMessage(ex.getMessage());
        rs.setData(ex.getMessage());

        return new ResponseEntity<>(rs, HttpStatus.CONFLICT);
    }

    // Handle RuntimeException (seat/customer validation errors)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ResponseStructure<String>> handlingRuntimeException(
            RuntimeException ex) {

        ResponseStructure<String> rs = new ResponseStructure<>();

        rs.setStatusCode(HttpStatus.CONFLICT.value());
        rs.setMessage(ex.getMessage());
        rs.setData(null);

       
        return new ResponseEntity<>(rs, HttpStatus.CONFLICT);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseStructure<HashMap<String, String>>> handleValidationException(
            MethodArgumentNotValidException ex) {

        ResponseStructure<HashMap<String, String>> structure =
                new ResponseStructure<>();
        structure.setStatusCode(HttpStatus.OK.value());
        structure.setMessage("DATA VALIDATION FAILED ErrorCount:"+ex.getErrorCount());

        HashMap<String, String> map = new HashMap<>();

        List<FieldError> fieldErrors =
                ex.getBindingResult().getFieldErrors();

        for (FieldError fieldError : fieldErrors) {
            map.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        structure.setData(map);

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }
    
}