// Define el paquete donde se encuentra el controlador
package com.proyecto1.prueba.controller;

// Importa la entidad Aprendiz
import com.proyecto1.prueba.model.Aprendiz;

// Importa la interfaz del servicio
import com.proyecto1.prueba.services.AprendizServices;

// Importa la inyeccion de dependencias
import org.springframework.beans.factory.annotation.Autowired;

// Importa las anotaciones REST de Spring Boot
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

// Indica que esta clase funcionara como controlador REST
@RestController

// Permite que un frontend en otro origen (ej. http://127.0.0.1:5500) consuma la API
@CrossOrigin(origins = "*")

// Define la ruta principal del controlador
@RequestMapping("/aprendiz")
public class AprendizController {

    // Inyecta el servicio para acceder a la logica del CRUD
    @Autowired
    private AprendizServices aprendizService;

    // =========================
    // CREATE - Guardar aprendiz
    // =========================
    // URL: POST /aprendiz/nuevo
    @PostMapping("/nuevo")
    public ResponseEntity<Aprendiz> newAprendiz(@Valid @RequestBody Aprendiz aprendiz) {

        // Valida que no exista ya un aprendiz con ese id
        if (this.aprendizService.existsById(aprendiz.getIdapr())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        // Envia el objeto al servicio para guardarlo en la BD
        Aprendiz creado = this.aprendizService.newAprendiz(aprendiz);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // =========================
    // READ - Mostrar aprendices
    // =========================
    // URL: GET /aprendiz/mostrar
    @GetMapping("/mostrar")
    public Iterable<Aprendiz> getAll() {

        // Retorna todos los aprendices registrados
        return this.aprendizService.getAll();
    }

    // =========================
    // UPDATE - Modificar aprendiz
    // =========================
    // URL: POST /aprendiz/modificar
    @PostMapping("/modificar")
    public ResponseEntity<Aprendiz> updateAprendiz(@Valid @RequestBody Aprendiz aprendiz) {

        // Envia el aprendiz actualizado al servicio
        Aprendiz actualizado = this.aprendizService.modifyAprendiz(aprendiz);

        if (actualizado == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(actualizado);
    }

    // =========================
    // DELETE - Eliminar aprendiz
    // =========================
    // URL: DELETE /aprendiz/eliminar/{id}
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<Void> deleteAprendiz(@PathVariable("id") long idapr) {

        // Envia el ID al servicio para eliminar el registro
        boolean eliminado = this.aprendizService.deleteAprendiz(idapr);

        if (!eliminado) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.noContent().build();
    }

    // ==========================================================
    // Manejo de errores de validacion (campos vacios, mal formato, etc.)
    // Convierte los errores de @Valid en un JSON legible:
    // { "nombre": "El nombre es obligatorio", "email": "..." }
    // ==========================================================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity.badRequest().body(errores);
    }
}
