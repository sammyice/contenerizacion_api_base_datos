package calendario.demo.core;
import org.springframework.stereotype.Service;

import calendario.demo.dominio.*;
import calendario.demo.infraestructura.*;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class FestivoServicio {
   private final FestivoRepositorio festivoRepositorio;
   private final CalendarioRepositorio calendarioRepositorio;
   private final PaisRepositorio paisRepositorio;

   public FestivoServicio(FestivoRepositorio festivoRepositorio, CalendarioRepositorio calendarioRepositorio, PaisRepositorio paisRepositorio) {
       this.festivoRepositorio = festivoRepositorio;
       this.calendarioRepositorio = calendarioRepositorio;
       this.paisRepositorio = paisRepositorio;
   }

   private LocalDate obtenerFechaFestivo(Festivo festivo, LocalDate pascua, int anio) {
        LocalDate fecha = null;
        Long tipoId = festivo.getTipo().getId();
        
        if (tipoId == 1L) { // fijo
            fecha = LocalDate.of(anio, festivo.getMes(), festivo.getDia());
        } else if (tipoId == 2L) { // fijo con traslado
            fecha = LocalDate.of(anio, festivo.getMes(), festivo.getDia());
            if (!fecha.getDayOfWeek().equals(DayOfWeek.MONDAY)) {
                fecha = fecha.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
            }
        } else if (tipoId == 3L) { // pascua
            fecha = pascua.plusDays(festivo.getDiasPascua());
        } else if (tipoId == 4L) { // pascua con traslado
            fecha = pascua.plusDays(festivo.getDiasPascua());
            if (!fecha.getDayOfWeek().equals(DayOfWeek.MONDAY)) {
                fecha = fecha.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
            }
        } else if (tipoId == 5L) { // puente festivo viernes
            fecha = LocalDate.of(anio, festivo.getMes(), festivo.getDia());
            if (fecha.getDayOfWeek() == DayOfWeek.FRIDAY) {
                fecha = fecha.plusDays(3); // Move to Monday
            }
        }
        return fecha;
    }

    public String esFestivo(Long idPais, LocalDate fecha) {
        int anio = fecha.getYear();
        LocalDate pascua = calcularDomingoPascua(anio);
        List<Festivo> lista = festivoRepositorio.getByPais(idPais);
        for (Festivo f : lista) {
            LocalDate festivo = obtenerFechaFestivo(f, pascua, anio);
            if (festivo.equals(fecha)) {
                return "Es Festivo";
            } 
        }
        return "No es Festivo";
    }

    public LocalDate calcularDomingoPascua(int anio) {
        int a = anio % 19;
        int b = anio % 4;
        int c = anio % 7;
        int d = (19 * a + 24) % 30;
        int e = (2 * b + 4 * c + 6 * d + 5) % 7;
        int dia = 15 + d + e;
        int mes = 3;
        if (dia > 31) {
            mes = 4;
            dia = dia - 31;
        }
        return LocalDate.of(anio, mes, dia);
    }

    public List<Map<String, Object>> listarFestivos(Long idPais, int anio) {
        LocalDate pascua = calcularDomingoPascua(anio);
        List<Festivo> lista = festivoRepositorio.getByPais(idPais);
        List<Map<String, Object>> resultado = new ArrayList<>();

        for (Festivo f : lista) {
            LocalDate fecha = obtenerFechaFestivo(f, pascua, anio);
            Map<String, Object> festivo = new HashMap<>();
            festivo.put("fecha", fecha.toString());
            festivo.put("nombre", f.getNombre());
            festivo.put("tipo", f.getTipo());
            resultado.add(festivo);
        }
        resultado.sort(Comparator.comparing(m -> LocalDate.parse((String) m.get("fecha"))));
        return resultado;
    }

    public boolean generarCalendario(Long idPais, int anio) {
        try {
            LocalDate inicio = LocalDate.of(anio, 1, 1);
            LocalDate fin = LocalDate.of(anio, 12, 31);
            LocalDate pascua = calcularDomingoPascua(anio);
            List<Festivo> lista = festivoRepositorio.getByPais(idPais);
            Optional<Pais> pais = paisRepositorio.findById(idPais);
            List<Calendario> dias = new ArrayList<>();

            if (pais.isEmpty()) {
                return false;
            }

            for (LocalDate d = inicio; !d.isAfter(fin); d = d.plusDays(1)) {
                Calendario calendario = new Calendario();
                calendario.setPais(pais.get());
                calendario.setFecha(d);

                LocalDate currentDate = d;
                Optional<Festivo> festivo = lista.stream()
                        .filter(f -> obtenerFechaFestivo(f, pascua, anio).equals(currentDate))
                        .findFirst();

                Tipo tipo = new Tipo();
                if (festivo.isPresent()) {
                    tipo.setId(3);
                    tipo.setNombre("Día festivo");
                    calendario.setTipo(tipo);
                    calendario.setDescripcion("Día festivo");
                } else if (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    tipo.setId(2);
                    tipo.setNombre("Fin de Semana");
                    calendario.setTipo(tipo);
                    calendario.setDescripcion("Fin de Semana");
                } else {
                    tipo.setId(1);
                    tipo.setNombre("Día laboral");
                    calendario.setTipo(tipo);
                    calendario.setDescripcion("Día laboral");
                }
                dias.add(calendario);
            }

            calendarioRepositorio.saveAll(dias);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Map<String, Object>> obtenerCalendario(Long idPais, int anio) {
        LocalDate fechaInicial = LocalDate.of(anio, 1, 1);
        LocalDate fechaFinal = LocalDate.of(anio, 12, 31);
        List<Calendario> calendario = calendarioRepositorio.findByPaisIdAndFechaBetween(idPais, fechaInicial, fechaFinal);

        List<Map<String, Object>> resultado = new ArrayList<>();
        System.out.println("Calendario: " + calendario);

        for (Calendario c : calendario) {
            Map<String, Object> item = new HashMap<>();
            LocalDate fecha = c.getFecha();
            item.put("id", c.getId());
            item.put("fecha", fecha.toString());
            item.put("descripcion", fecha.getDayOfWeek().toString());
            
            // Create a map for the tipo object
            Map<String, Object> tipoMap = new HashMap<>();
            if (c.getTipo() != null) {
                tipoMap.put("id", c.getTipo().getId());
                tipoMap.put("nombre", c.getTipo().getNombre());
            }
            item.put("tipo", tipoMap);
            resultado.add(item);
        }
        return resultado;
    }
}