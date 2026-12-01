package br.com.baozi.controller;

import java.net.URI;
import java.util.List;

import br.com.baozi.model.Pedido;
import br.com.baozi.repository.PedidoRepository;
import br.com.baozi.repository.ClienteRepository;
import br.com.baozi.repository.ProdutoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProdutoRepository produtos;

    public PedidoController(PedidoRepository pedidos, ClienteRepository clientes, ProdutoRepository produtos) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.produtos = produtos;
    }

    public record Cadastro(
            @NotNull @Positive Long clienteId,
            @NotNull @Positive Long produtoId,
            @NotNull @Positive Integer quantidade) {}

    @PostMapping
    @Transactional
    public ResponseEntity<Pedido> criar(@Valid @RequestBody Cadastro dados) {
        var cliente = clientes.findById(dados.clienteId()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Cliente inexistente"));
        var produto = produtos.findById(dados.produtoId()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Produto inexistente"));
        var registro = pedidos.save(new Pedido(cliente, produto, dados.quantidade()));
        return ResponseEntity.created(URI.create("/pedidos/" + registro.getId())).body(registro);
    }

    @GetMapping
    public List<Pedido> listar() {
        return pedidos.findAll();
    }

    @GetMapping("/{id}")
    public Pedido consultar(@PathVariable Long id) {
        return pedidos.findById(id).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Registro inexistente"));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pedidos.delete(consultar(id));
        pedidos.flush();
        return ResponseEntity.noContent().build();
    }
}
