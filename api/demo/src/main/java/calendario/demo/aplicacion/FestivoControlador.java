package calendario.demo.aplicacion;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import calendario.demo.core.FestivoServicio;

@RestController
@RequestMapping("/api/calendario")
public class FestivoControlador {
  private final FestivoServicio festivoServicio;

    public FestivoControlador(FestivoServicio festivoServicio) {
         this.festivoServicio = festivoServicio;
    }
  
   @GetMapping("/verificar/{idPais}/{anio}/{mes}/{dia}")
    public String esFestivo(@PathVariable Long idPais, @PathVariable String anio, @PathVariable String mes, @PathVariable String dia) {
        try {
            LocalDate localDate = LocalDate.parse(anio + "-" + mes + "-" + dia);
            return festivoServicio.esFestivo(idPais, localDate);
        } catch (Exception e) {
            return "No es una fecha válida";
        }
    }

    @GetMapping("/festivos/{idPais}/{anio}")
    public List<Map<String, Object>> listarFestivos(@PathVariable Long idPais, @PathVariable String anio) {
        return festivoServicio.listarFestivos(idPais, Integer.parseInt(anio));
    }

    @GetMapping("/generar/{idPais}/{anio}")
    public boolean generarCalendario(@PathVariable Long idPais, @PathVariable String anio) {
        return festivoServicio.generarCalendario(idPais, Integer.parseInt(anio));
    } 

    @GetMapping("/listar/{idPais}/{anio}")
    public List<Map<String, Object>> obtenerCalendario(@PathVariable Long idPais, @PathVariable String anio) {
        return festivoServicio.obtenerCalendario(idPais, Integer.parseInt(anio));
    }
}
