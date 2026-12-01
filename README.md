# Baozi Store

API REST para cadastrar clientes, controlar a disponibilidade de produtos e registrar a compra de um produto por pedido.

## Execução local

Com Java 17 ou superior e Maven 3.6.3 ou superior instalados, execute na pasta que contém o `pom.xml`:

```sh
mvn spring-boot:run
```

A API atende em `http://localhost:8080`. O H2 salva os registros em `dados/`, dentro do diretório de execução. Para gerar o JAR, use `mvn clean package` e execute `java -jar target/baozi-store-1.0.0.jar`.

## Recursos

| Recurso | Campos de cadastro |
| --- | --- |
| `/clientes` | `nome` (até 120 caracteres), `clienteDesde` (AAAA-MM-DD) |
| `/produtos` | `nome`, `preco` (positivo, até duas casas decimais), `estoque` (booleano) |
| `/pedidos` | `clienteId`, `produtoId`, `quantidade` (inteiro positivo) |

Envie JSON com POST para criar (201). Use GET na coleção para listar (200), GET em `/{id}` para consultar (200) e DELETE em `/{id}` para excluir (204). O ID é gerado pelo banco. A resposta do pedido inclui os dados do cliente e do produto. A API retorna 400 para campos inválidos, 404 para referências inexistentes e 409 ao excluir cliente ou produto vinculado a pedido.

## Teste com Postman

Importe [a coleção](postman/Baozi-Store.postman_collection.json) e execute as 12 requisições em ordem no Collection Runner. A coleção usa um cliente fictício, guarda os IDs recebidos e verifica o status de cada resposta. O último grupo exclui os registros criados durante a execução.
