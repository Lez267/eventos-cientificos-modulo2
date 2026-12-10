package mx.uv.eventos.common.security;

import mx.uv.eventos.common.api.ApiException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limitador de tasa en memoria por IP y operación para proteger formularios públicos y login (RNF-SEG-08).
 */
@Service
public class RateLimitService {

    private final Map<String, Deque<Long>> ventanas = new ConcurrentHashMap<>();

    public void verificar(String clave, int maxIntentos, long ventanaSegundos) {
        long ahora = Instant.now().getEpochSecond();
        long limite = ahora - ventanaSegundos;
        Deque<Long> marcas = ventanas.computeIfAbsent(clave, k -> new ArrayDeque<>());
        synchronized (marcas) {
            while (!marcas.isEmpty() && marcas.peekFirst() < limite) {
                marcas.pollFirst();
            }
            if (marcas.size() >= maxIntentos) {
                throw ApiException.tooManyRequests(
                        "Se han realizado demasiados intentos en poco tiempo. Espera unos minutos e inténtalo nuevamente.");
            }
            marcas.addLast(ahora);
        }
    }

    public void reiniciarTodo() {
        ventanas.clear();
    }
}
