package com.utp.videojuegos.service;

import com.utp.videojuegos.model.Videojuego;
import com.utp.videojuegos.repository.VideojuegoRepository;
import com.utp.videojuegos.exception.StockInsuficienteException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class VideojuegoService {

    private final VideojuegoRepository repository;

    public VideojuegoService(VideojuegoRepository repository) {
        this.repository = repository;
    }

    // Consultar todos los videojuegos
    public List<Videojuego> listar() {

        List<Videojuego> videojuegos = repository.findAll();

        for (Videojuego videojuego : videojuegos) {

            long disponibles = repository.contarLicenciasDisponibles(
                    videojuego.getId()
            );

            videojuego.setStock(Math.toIntExact(disponibles));
        }

        return videojuegos;
    }

    // Buscar un videojuego por su ID
    public Optional<Videojuego> buscarPorId(Long id) {
    return repository.findById(id).map(v -> {
        v.setStock(Math.toIntExact(repository.contarLicenciasDisponibles(id)));
        return v;
    });
}

    // Registrar un nuevo videojuego y generar 3 licencias disponibles por defecto
   @Transactional
    public Videojuego crear(Videojuego videojuego) {
    int cantidad = videojuego.getStock() != null ? videojuego.getStock() : 3;
    videojuego.setId(null);
    Videojuego guardado = repository.save(videojuego);

    generarLicencias(guardado.getId(), cantidad);

    guardado.setStock(cantidad);
    return guardado;
}

    // Actualizar un videojuego existente
    @Transactional
    public Optional<Videojuego> actualizar(Long id, Videojuego datos) {
    return repository.findById(id).map(videojuego -> {

        videojuego.setTitulo(datos.getTitulo());
        videojuego.setDescripcion(datos.getDescripcion());
        videojuego.setGenero(datos.getGenero());
        videojuego.setPlataforma(datos.getPlataforma());
        videojuego.setPrecio(datos.getPrecio());
        videojuego.setImagenUrl(datos.getImagenUrl());
        if (datos.getActivo() != null) {
            videojuego.setActivo(datos.getActivo());
        }

        Videojuego guardado = repository.save(videojuego);

        int actual = Math.toIntExact(repository.contarLicenciasDisponibles(id));
        Integer deseado = datos.getStock();

        if (deseado != null && deseado < actual) {
            throw new StockInsuficienteException(
                "Solo se pueden reponer licencias. El stock actual es " + actual
                + "; ingresa " + actual + " o más.");
        }
        if (deseado != null && deseado > actual) {
            generarLicencias(id, deseado - actual);
            actual = deseado;
        }

        guardado.setStock(actual);
        return guardado;
    });
}

    @Transactional
    public boolean eliminar(Long id) {
        return repository.findById(id).map(v -> {
            v.setActivo(false);
            repository.save(v);
            return true;
        }).orElse(false);
    }

    private void generarLicencias(Long videojuegoId, int cantidad) {
    for (int i = 0; i < cantidad; i++) {
        String sufijo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        repository.insertarLicencia(videojuegoId, "KEY-" + videojuegoId + "-" + sufijo);
    }
}
}