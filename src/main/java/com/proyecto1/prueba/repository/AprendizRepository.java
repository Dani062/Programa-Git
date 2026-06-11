package com.proyecto1.prueba.repository;

// Importa la entidad Aprendiz para trabajar con ella en la BD
import com.proyecto1.prueba.model.Aprendiz;


// Importa JpaRepository de Spring Data JPA
// para acceder a métodos CRUD automáticos
import org.springframework.data.jpa.repository.JpaRepository;

// Define una interfaz llamada AprendizRepository
// que hereda de JpaRepository
public interface AprendizRepository extends JpaRepository<Aprendiz, Long> {

}