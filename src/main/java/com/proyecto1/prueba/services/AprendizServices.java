// Define el paquete donde se encuentra la interfaz service
package com.proyecto1.prueba.services;

// Importa la entidad Aprendiz
import com.proyecto1.prueba.model.Aprendiz;
import java.util.Optional;

// Interfaz de servicio para manejar la lógica del Aprendiz
public interface AprendizServices {

    // Método para guardar un nuevo aprendiz
    Aprendiz newAprendiz(Aprendiz newAprendiz);

    // Método para consultar todos los aprendices
    Iterable<Aprendiz> getAll();

    // Método para modificar un aprendiz existente.
    // Devuelve Optional vacío si no existe, en lugar de null (corrige D07)
    Optional<Aprendiz> modifyAprendiz(Aprendiz aprendiz);

    // Método para eliminar un aprendiz por su ID
    boolean deleteAprendiz(long idapr);

    // Método para verificar si ya existe un aprendiz con ese ID
    boolean existsById(long idapr);
}