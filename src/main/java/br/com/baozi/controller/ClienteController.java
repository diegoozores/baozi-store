package br.com.baozi.controller;

import java.time.LocalDate;
import java.net.URI;
import java.util.List;

import br.com.baozi.model.Cliente;
import br.com.baozi.repository.ClienteRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteRepository clientes;

    public ClienteController(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    public record Cadastro(
            @NotBlank @Size(max = 120) String nome,
            @NotNull LocalDate clienteDesde) {}

    @PostMapping
    @Transactional
    public ResponseEntity<Cliente> criar(@Valid @RequestBody Cadastro dados) {
        var registro = clientes.save(new Cliente(dados.nome(), dados.clienteDesde()));
        return ResponseEntity.created(URI.create("/clientes/" + registro.getId())).body(registro);
    }

    @GetMapping
    public List<Cliente> listar() {
        return clientes.findAll();
    }

    @GetMapping("/{id}")
    public Cliente consultar(@PathVariable Long id) {
        return clientes.findById(id).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Registro inexistente"));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        clientes.delete(consultar(id));
        clientes.flush();
        return ResponseEntity.noContent().build();
    }
}
