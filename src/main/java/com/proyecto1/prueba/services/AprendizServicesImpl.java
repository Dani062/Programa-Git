package com.proyecto1.prueba.services;

import com.proyecto1.prueba.model.Aprendiz;
import com.proyecto1.prueba.repository.AprendizRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
// Indica que esta clase es un servicio de Spring
@Service
public class AprendizServicesImpl implements AprendizServices {
    // Inyecta el repositorio para acceder a la base de datos
    @Autowired
    private AprendizRepository aprendizRepository;
    // CREATE: Guarda un nuevo aprendiz
    @Override
    public Aprendiz newAprendiz(Aprendiz newAprendiz) {
        return aprendizRepository.save(newAprendiz);
    }
    // READ: Consulta todos los aprendices
    @Override
    public Iterable<Aprendiz> getAll() {
        return aprendizRepository.findAll();
    }
    // UPDATE: Modifica un aprendiz existente
    @Override
    public Aprendiz modifyAprendiz(Aprendiz aprendiz) {

        // Busca el aprendiz por su ID
        Optional<Aprendiz> aprendizEncontrado =
                aprendizRepository.findById(aprendiz.getIdapr());
        // Si existe, actualiza sus datos
        if (aprendizEncontrado.isPresent()) {
            Aprendiz aprendizActual = aprendizEncontrado.get();
            aprendizActual.setNombre(aprendiz.getNombre());
            aprendizActual.setApellido(aprendiz.getApellido());
            aprendizActual.setEmail(aprendiz.getEmail());
            // Guarda los cambios en la BD
            return aprendizRepository.save(aprendizActual);
        }
        // Si no existe, retorna null
        return null;
    }
    // DELETE: Elimina un aprendiz por ID
    @Override
    public boolean deleteAprendiz(long idapr) {
        // Busca si el aprendiz existe
        Optional<Aprendiz> aprendizEncontrado =
                aprendizRepository.findById(idapr);
        // Si existe, lo elimina
        if (aprendizEncontrado.isPresent()) {
            aprendizRepository.delete(aprendizEncontrado.get());
            return true;
        }
        // Si no existe, retorna false
        return false;
    }
    // Verifica si ya existe un aprendiz con ese ID (para evitar duplicados al crear)
    @Override
    public boolean existsById(long idapr) {
        return aprendizRepository.existsById(idapr);
    }
}