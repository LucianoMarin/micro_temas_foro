package com.microservicio.temasforo;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.microservicio.temasforo.Exceptions.ComentarioNotFoundException;
import com.microservicio.temasforo.Exceptions.PublicacionNotFoundException;
import com.microservicio.temasforo.controllers.ControllerComentario;
import com.microservicio.temasforo.controllers.ControllerPublicacion;
import com.microservicio.temasforo.models.Comentario;
import com.microservicio.temasforo.models.Publicacion;
import com.microservicio.temasforo.repository.ComentarioRepository;
import com.microservicio.temasforo.repository.PublicacionRepository;
import com.microservicio.temasforo.service.ComentarioServiceImp;
import com.microservicio.temasforo.service.PublicacionServiceImp;

@SpringBootTest
class TemasforoApplicationTests {

    @Autowired private PublicacionRepository publicacionRepository;
    @Autowired private ComentarioRepository comentarioRepository;
    @Autowired private PublicacionServiceImp publicacionService;
    @Autowired private ComentarioServiceImp comentarioService;
    @Autowired private ControllerPublicacion publicacionController;
    @Autowired private ControllerComentario comentarioController;

    @BeforeEach
    void limpiarBaseDePrueba() {
        comentarioRepository.deleteAll();
        publicacionRepository.deleteAll();
    }

    @Test
    void contextLoads() {
        assertNotNull(publicacionService);
        assertNotNull(comentarioService);
    }

    @Test
    void publicacionServiceCreaBuscaFiltraModificaYElimina() {
        Publicacion created = publicacionService.crearPublicacion(publicacion(
                "Primer tema", "contenido", true, 11L));
        assertEquals(1, publicacionService.mostrarPublicaciones().size());
        assertEquals(created.getId(), publicacionService.buscarPublicacion(created.getId()).getId());
        assertEquals("Primer tema", publicacionService.buscarPublicacionPorNombre("Primer tema").getTitulo());
        assertNull(publicacionService.buscarPublicacionPorNombre("inexistente"));

        Publicacion edited = publicacionService.modificarPublicacion(created.getId(),
                publicacion("Tema actualizado", "nuevo contenido", false, 12L));
        assertEquals("Tema actualizado", edited.getTitulo());
        assertEquals("nuevo contenido", edited.getContenido());
        assertFalse(edited.isEstado());
        assertEquals(12L, edited.getIdUsuario());

        Publicacion unchanged = publicacionService.modificarPublicacion(created.getId(),
                publicacion(" ", "", false, null));
        assertEquals("Tema actualizado", unchanged.getTitulo());
        assertEquals("nuevo contenido", unchanged.getContenido());
        assertFalse(unchanged.isEstado());

        Publicacion reactivated = publicacionService.modificarPublicacion(created.getId(),
                publicacion(null, null, true, null));
        assertTrue(reactivated.isEstado());
        publicacionService.eliminarPublicacion(created.getId());
        assertTrue(publicacionService.mostrarPublicaciones().isEmpty());
        assertThrows(PublicacionNotFoundException.class, () -> publicacionService.eliminarPublicacion(-1L));
    }

    @Test
    void comentarioServiceCreaModificaBuscaListaYElimina() {
        Publicacion publication = publicacionRepository.save(publicacion(
                "Tema", "contenido", true, 21L));
        Comentario created = comentarioService.crearComentario(
                new Comentario("comentario", publication, LocalDate.now(), 31L));
        assertEquals(1, comentarioService.mostrarComentarios().size());
        assertEquals(created.getId(), comentarioService.buscarcComentario(created.getId()).getId());

        Comentario edited = comentarioService.modificarComentario(created.getId(),
                new Comentario("respuesta", publication, LocalDate.now().minusDays(1), 32L));
        assertEquals("respuesta", edited.getContenido());
        assertEquals(32L, edited.getIdUsuario());
        assertEquals(LocalDate.now().minusDays(1), edited.getFechaPublicacion());

        Comentario unchanged = comentarioService.modificarComentario(created.getId(),
                new Comentario(" ", null, null, null));
        assertEquals("respuesta", unchanged.getContenido());
        assertEquals(32L, unchanged.getIdUsuario());
        assertThrows(java.util.NoSuchElementException.class,
                () -> comentarioService.buscarcComentario(-1L));

        comentarioService.eliminarComentario(created.getId());
        assertTrue(comentarioService.mostrarComentarios().isEmpty());
        assertThrows(ComentarioNotFoundException.class,
                () -> comentarioService.eliminarComentario(-1L));
    }

    @Test
    void controladoresDeleganOperacionesDePublicacionesYComentarios() {
        Publicacion publication = publicacionController.crearPublicacion(
                publicacion("Controller", "texto", true, 41L));
        assertEquals(1, publicacionController.mostrarPublicaciones().size());
        assertEquals(publication.getId(), publicacionController.buscarPublicacion(publication.getId()).getId());
        assertEquals(publication.getId(), publicacionController.buscarPorTitulo(
                new Publicacion("Controller")).getId());
        assertEquals("Controller editado", publicacionController.modificarPublicacion(
                publication.getId(), publicacion("Controller editado", null, true, null)).getTitulo());

        Comentario comment = comentarioController.creaComentario(
                new Comentario("Comentario desde controlador", publication, LocalDate.now(), 51L));
        assertEquals(1, comentarioController.mostrarComentarios().size());
        assertEquals(comment.getId(), comentarioController.buscarComentario(comment.getId()).getId());
        assertEquals("Actualizado", comentarioController.modificarComentario(comment.getId(),
                new Comentario("Actualizado", null, null, null)).getContenido());

        comentarioController.eliminarComentario(comment.getId());
        publicacionController.elimianrPublicacion(publication.getId());
        assertTrue(comentarioController.mostrarComentarios().isEmpty());
        assertTrue(publicacionController.mostrarPublicaciones().isEmpty());
    }

    private Publicacion publicacion(String titulo, String contenido, boolean estado, Long usuarioId) {
        return new Publicacion(titulo, contenido, LocalDate.now(), estado, usuarioId);
    }
}
