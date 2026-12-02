package cl.duoc.colegio.academic.kafka.service;

import cl.duoc.colegio.academic.kafka.dto.NotaEventoDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

@Service
@Slf4j
public class AnaliticaNotasService {

    private final Map<String, LongAdder> cantidad = new ConcurrentHashMap<>();
    private final Map<String, DoubleAdder> suma = new ConcurrentHashMap<>();

    public void registrar(NotaEventoDto ev) {
        if (ev.asignatura() == null || ev.asignatura().isBlank()) {
            throw new IllegalArgumentException("La asignatura es obligatoria");
        }
        if (ev.valor() == null || ev.valor() < 1.0 || ev.valor() > 7.0) {
            throw new IllegalArgumentException("Nota fuera de rango (1.0 a 7.0): " + ev.valor());
        }
        cantidad.computeIfAbsent(ev.asignatura(), k -> new LongAdder()).increment();
        suma.computeIfAbsent(ev.asignatura(), k -> new DoubleAdder()).add(ev.valor());
        log.info("Analítica: {} tiene {} notas, promedio {}",
                ev.asignatura(),
                cantidad.get(ev.asignatura()).sum(),
                promedioPorAsignatura().get(ev.asignatura()));
    }

    public Map<String, Double> promedioPorAsignatura() {
        Map<String, Double> resultado = new HashMap<>();
        cantidad.forEach((asig, n) -> resultado.put(asig, suma.get(asig).sum() / n.sum()));
        return resultado;
    }
}