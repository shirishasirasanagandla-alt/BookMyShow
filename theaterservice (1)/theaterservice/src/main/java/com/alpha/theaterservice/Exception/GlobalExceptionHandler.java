
package com.alpha.theaterservice.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.alpha.theaterservice.dto.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TheaterAlreadyExistWithContactException.class)
    public ResponseEntity<ResponseStructure<String>> handlingexception(
            TheaterAlreadyExistWithContactException ex) {

        // Print error message in console
        System.out.println("THEATRE NOT CREATED");
        System.out.println("Reason: " + ex.getMessage());

        // Create response object
        ResponseStructure<String> responseStructure =
                new ResponseStructure<>();

        responseStructure.setStatusCode(HttpStatus.CONFLICT.value());
        responseStructure.setMessage(ex.getMessage());
        responseStructure.setData(ex.getMessage());

        // Return 409 Conflict response
        return new ResponseEntity<>(
                responseStructure, HttpStatus.CONFLICT);
    }
@ExceptionHandler(TheatreNotFoundException.class)
public ResponseEntity<ResponseStructure<String>> handleTheatreNotFound(
        TheatreNotFoundException ex) {

    System.out.println("THEATRE NOT FOUND");
    System.out.println("Reason: " + ex.getMessage());

    ResponseStructure<String> responseStructure =
            new ResponseStructure<>();

    responseStructure.setStatusCode(HttpStatus.NOT_FOUND.value());
    responseStructure.setMessage(ex.getMessage());
    responseStructure.setData(ex.getMessage());

    return new ResponseEntity<>(
            responseStructure, HttpStatus.NOT_FOUND);
}
@ExceptionHandler(ShowAlreadyExistsException.class)
public ResponseEntity<ResponseStructure<String>> handleShowAlreadyExists(
        ShowAlreadyExistsException ex) {

    ResponseStructure<String> response = new ResponseStructure<>();
    response.setStatusCode(HttpStatus.CONFLICT.value());
    response.setMessage(ex.getMessage());
    response.setData(null);

    return new ResponseEntity<>(response, HttpStatus.CONFLICT);
}


}
