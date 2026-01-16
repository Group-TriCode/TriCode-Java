# Sistema de Pagamento TriCode

Sistema de pagamento desenvolvido para a empresa TriCode, integrado com a API Pagarme.

## Funcionalidades

- ✅ Processamento de pagamentos via débito, crédito, PIX e boleto
- ✅ Integração com Pagarme
- ✅ Gestão de clientes, produtos e pedidos
- ✅ API REST completa
- ✅ Banco de dados MySQL

## Tecnologias

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- MySQL
- Pagarme API
- Lombok

## Configuração

### 1. Banco de Dados

Certifique-se de ter o MySQL instalado e configurado. O sistema criará automaticamente o banco de dados `tricode_pagamentos` se não existir.

### 2. Configuração do Pagarme

1. Acesse o [dashboard do Pagarme](https://dashboard.pagar.me/)
2. Obtenha sua chave de API (sandbox para testes ou produção)
3. Edite o arquivo `src/main/resources/application.properties` e substitua `SUA_CHAVE_API_PAGARME_AQUI` pela sua chave

### 3. Executar o Projeto

```bash
mvn spring-boot:run
```

O servidor estará disponível em `http://localhost:8080`

## Endpoints da API

### Clientes

- `POST /api/clientes` - Criar cliente
- `GET /api/clientes` - Listar todos os clientes
- `GET /api/clientes/{id}` - Buscar cliente por ID

### Produtos

- `POST /api/produtos` - Criar produto
- `GET /api/produtos` - Listar produtos (use `?apenasAtivos=true` para filtrar)
- `GET /api/produtos/{id}` - Buscar produto por ID

### Pedidos

- `POST /api/pedidos` - Criar pedido
- `GET /api/pedidos/{id}` - Buscar pedido por ID
- `GET /api/pedidos/cliente/{clienteId}` - Listar pedidos de um cliente

### Pagamentos

- `POST /api/pagamentos` - Processar pagamento
- `GET /api/pagamentos/{id}` - Buscar pagamento por ID
- `GET /api/pagamentos/pedido/{pedidoId}` - Listar pagamentos de um pedido
- `PUT /api/pagamentos/atualizar/{idPagarme}` - Atualizar status do pagamento

## Exemplo de Uso

### 1. Criar um Cliente

```json
POST /api/clientes
{
  "nome": "João Silva",
  "email": "joao@example.com",
  "cpf": "12345678900",
  "telefone": "11999999999"
}
```

### 2. Criar um Produto

```json
POST /api/produtos
{
  "nome": "Sistema de Gestão",
  "descricao": "Sistema completo de gestão empresarial",
  "preco": 2999.00,
  "ativo": true
}
```

### 3. Criar um Pedido

```json
POST /api/pedidos
{
  "clienteId": 1,
  "itens": [
    {
      "produtoId": 1,
      "quantidade": 1
    }
  ]
}
```

### 4. Processar Pagamento (PIX)

```json
POST /api/pagamentos
{
  "pedidoId": 1,
  "tipoPagamento": "PIX",
  "valor": 2999.00,
  "cliente": {
    "nome": "João Silva",
    "email": "joao@example.com",
    "cpf": "12345678900",
    "telefone": "11999999999",
    "endereco": {
      "cep": "01310100",
      "rua": "Avenida Paulista",
      "numero": "1000",
      "complemento": "Apto 101",
      "bairro": "Bela Vista",
      "cidade": "São Paulo",
      "estado": "SP"
    }
  }
}
```

### 5. Processar Pagamento (Cartão)

```json
POST /api/pagamentos
{
  "pedidoId": 1,
  "tipoPagamento": "CREDITO",
  "valor": 2999.00,
  "dadosCartao": {
    "numero": "4111111111111111",
    "nomePortador": "JOAO SILVA",
    "validade": "12/25",
    "cvv": "123",
    "parcelas": 1
  },
  "cliente": {
    "nome": "João Silva",
    "email": "joao@example.com",
    "cpf": "12345678900",
    "telefone": "11999999999",
    "endereco": {
      "cep": "01310100",
      "rua": "Avenida Paulista",
      "numero": "1000",
      "complemento": "Apto 101",
      "bairro": "Bela Vista",
      "cidade": "São Paulo",
      "estado": "SP"
    }
  }
}
```

## Estrutura do Banco de Dados

O sistema cria automaticamente as seguintes tabelas:

- `clientes` - Dados dos clientes
- `produtos` - Catálogo de produtos/sistemas
- `pedidos` - Pedidos realizados
- `itens_pedido` - Itens de cada pedido
- `pagamentos` - Registros de pagamentos

## Observações Importantes

1. **Chave do Pagarme**: Configure sua chave de API no arquivo `application.properties`
2. **Ambiente Sandbox**: Use a chave de sandbox para testes
3. **Valores**: Os valores são enviados em centavos para o Pagarme (conversão automática)
4. **Webhook**: Considere implementar webhooks do Pagarme para atualização automática de status

## Próximos Passos

- [ ] Implementar webhook do Pagarme
- [ ] Adicionar autenticação/autorização
- [ ] Implementar relatórios
- [ ] Adicionar testes unitários e de integração
- [ ] Implementar cache
- [ ] Adicionar documentação Swagger/OpenAPI
