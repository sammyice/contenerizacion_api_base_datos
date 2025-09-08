package calendario.demo.infraestructura;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import calendario.demo.dominio.Calendario;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CalendarioRepositorio extends JpaRepository<Calendario, Long> {
    List<Calendario> findByPaisIdAndFechaBetween(Long paisId, LocalDate fechaInicial, LocalDate fechaFinal);
}
