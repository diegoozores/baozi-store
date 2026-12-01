package br.com.baozi.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import br.com.baozi.model.Produto;
import br.com.baozi.repository.ProdutoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private final ProdutoRepository produtos;

    public ProdutoController(ProdutoRepository produtos) {
        this.produtos = produtos;
    }

    public record Cadastro(
            @NotBlank @Size(max = 120) String nome,
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal preco,
            @NotNull Boolean estoque) {}

    @PostMapping
    @Transactional
    public ResponseEntity<Produto> criar(@Valid @RequestBody Cadastro dados) {
        var registro = produtos.save(new Produto(dados.nome(), dados.preco(), dados.estoque()));
        return ResponseEntity.created(URI.create("/produtos/" + registro.getId())).body(registro);
    }

    @GetMapping
    public List<Produto> listar() {
        return produtos.findAll();
    }

    @GetMapping("/{id}")
    public Produto consultar(@PathVariable Long id) {
        return produtos.findById(id).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Registro inexistente"));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        produtos.delete(consultar(id));
        produtos.flush();
        return ResponseEntity.noContent().build();
    }
}
