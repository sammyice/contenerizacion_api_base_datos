package calendario.demo.infraestructura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import calendario.demo.dominio.Pais;

@Repository
public interface PaisRepositorio extends JpaRepository<Pais, Long> {
}
