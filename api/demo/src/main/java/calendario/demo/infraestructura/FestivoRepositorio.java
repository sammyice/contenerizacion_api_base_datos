package calendario.demo.infraestructura;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import calendario.demo.dominio.Festivo;

@Repository
public interface FestivoRepositorio extends JpaRepository<Festivo, Long> {
    @Query("SELECT f FROM Festivo f WHERE f.pais.id=:idPais ORDER BY f.nombre ASC")
    public List<Festivo> getByPais(Long idPais);
}