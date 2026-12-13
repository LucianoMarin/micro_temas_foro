package com.microservicio.temasforo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.microservicio.temasforo.Exceptions.ComentarioAlreadyExistException;
import com.microservicio.temasforo.Exceptions.ComentarioNotFoundException;
import com.microservicio.temasforo.Exceptions.GlobalException;
import com.microservicio.temasforo.Exceptions.PublicacionAlreadyExistException;
import com.microservicio.temasforo.Exceptions.PublicacionNotFoundException;
import com.microservicio.temasforo.models.Comentario;
import com.microservicio.temasforo.models.Publicacion;

class GlobalExceptionTests {

    private final GlobalException handler = new GlobalException();

    @Test
    void convierteErroresDeRutaYRecursosEn404() {
        assertEquals(HttpStatus.NOT_FOUND,
                handler.handle404(new NoHandlerFoundException("GET", "/missing", new HttpHeaders())).getStatusCode());
        assertEquals("Ruta no encontrada",
                handler.handle404(new NoHandlerFoundException("GET", "/missing", new HttpHeaders())).getBody());
        assertEquals(HttpStatus.NOT_FOUND,
                handler.handleNoSuchElementException(new NoSuchElementException()).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                handler.errorNoEncontrado(new PublicacionNotFoundException("publicación ausente")).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                handler.errorNoEncontrado(new ComentarioNotFoundException("comentario ausente")).getStatusCode());
    }

    @Test
    void convierteDuplicadosEn409ConMensaje() {
        assertEquals(HttpStatus.CONFLICT,
                handler.handleUsuarioAlreadyExist(new PublicacionAlreadyExistException("duplicada")).getStatusCode());
        assertEquals(HttpStatus.CONFLICT,
                handler.handleUsuarioAlreadyExist(new ComentarioAlreadyExistException("duplicado")).getStatusCode());

        var response = handler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("duplicate key"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().get("status"));
        assertEquals(HttpStatus.CONFLICT.getReasonPhrase(), response.getBody().get("error"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    void modelosSoportanLosConstructoresPublicos() {
        Publicacion publication = new Publicacion(
                7L, "titulo", "contenido", java.time.LocalDate.now(), true, 9L);
        assertEquals(7L, publication.getId());
        assertEquals("titulo", new Publicacion("titulo").getTitulo());

        Comentario comment = new Comentario(
                8L, "texto", publication, java.time.LocalDate.now(), 10L);
        assertEquals(8L, comment.getId());
        assertEquals("texto", new Comentario(
                "texto", publication, java.time.LocalDate.now(), 10L).getContenido());
    }
}
