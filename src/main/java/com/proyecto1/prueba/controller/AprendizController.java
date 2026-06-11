// Define el paquete donde se encuentra el controlador
package com.proyecto1.prueba.controller;

// Importa la entidad Aprendiz
import com.proyecto1.prueba.model.Aprendiz;

// Importa la interfaz del servicio
import com.proyecto1.prueba.services.AprendizServices;

// Importa la inyección de dependencias
import org.springframework.beans.factory.annotation.Autowired;

// Importa las anotaciones REST de Spring Boot
import org.springframework.web.bind.annotation.*;

// Indica que esta clase funcionará como controlador REST
@RestController

// Define la ruta principal del controlador
@RequestMapping("/aprendiz")
public class AprendizController {

    // Inyecta el servicio para acceder a la lógica del CRUD
    @Autowired
    private AprendizServices aprendizService;

    // =========================
    // CREATE - Guardar aprendiz
    // =========================
    // URL: POST /aprendiz/nuevo
    @PostMapping("/nuevo")
    public Aprendiz newAprendiz(@RequestBody Aprendiz aprendiz) {

        // Envía el objeto al servicio para guardarlo en la BD
        return this.aprendizService.newAprendiz(aprendiz);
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
    public Aprendiz updateAprendiz(@RequestBody Aprendiz aprendiz) {

        // Envía el aprendiz actualizado al servicio
        return this.aprendizService.modifyAprendiz(aprendiz);
    }

    // =========================
    // DELETE - Eliminar aprendiz
    // =========================
    // URL: DELETE /aprendiz/eliminar/{id}
    @DeleteMapping("/eliminar/{id}")
    public boolean deleteAprendiz(@PathVariable("id") long idapr) {

        // Envía el ID al servicio para eliminar el registro
        return this.aprendizService.deleteAprendiz(idapr);
    }
}