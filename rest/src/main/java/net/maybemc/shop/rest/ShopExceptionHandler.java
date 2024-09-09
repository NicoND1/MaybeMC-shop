package net.maybemc.shop.rest;

import net.maybemc.meybee.api.Meybee;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;

import java.util.logging.Level;

/**
 * @author Nico_ND1
 */
@ControllerAdvice
public class ShopExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handle(ResponseStatusException exception, WebRequest request) {
        if (exception.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
            Meybee.getLogger().log(Level.WARNING, "Error handling request " + request.getContextPath(), exception);
        }
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getReason());
    }

}
