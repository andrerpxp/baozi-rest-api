package com.baozistore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baozistore.model.Pedido;
import com.baozistore.model.Cliente;
import com.baozistore.model.Produto;
import com.baozistore.repository.PedidoRepository;
import com.baozistore.repository.ClienteRepository;
import com.baozistore.repository.ProdutoRepository;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

	@Autowired
	private PedidoRepository repository;

	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private ProdutoRepository produtoRepository;

	// lista todos os pedidos
	@GetMapping
	public List<Pedido> findAll() {
		return repository.findAll();
	}

	// busca um pedido pelo id (404 se não existir)
	@GetMapping("/{id}")
	public ResponseEntity<Pedido> findById(@PathVariable Long id) {
		return repository.findById(id).map(pedido -> ResponseEntity.ok().body(pedido))
				.orElse(ResponseEntity.notFound().build());
	}

	// cadastra um novo pedido
	// busca cliente e produto no banco para validar e devolver os dados completos
	@PostMapping
	public ResponseEntity<Pedido> create(@RequestBody Pedido pedido) {
		Cliente cliente = clienteRepository.findById(pedido.getCliente().getId()).orElse(null);
		Produto produto = produtoRepository.findById(pedido.getProduto().getId()).orElse(null);

		// se o cliente ou o produto não existir, não salva o pedido
		if (cliente == null || produto == null) {
			return ResponseEntity.badRequest().build();
		}

		pedido.setCliente(cliente);
		pedido.setProduto(produto);
		return ResponseEntity.ok().body(repository.save(pedido));
	}

	// apaga um pedido pelo id (404 se não existir)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		return repository.findById(id).map(pedido -> {
			repository.deleteById(id);
			return ResponseEntity.ok().<Void>build();
		}).orElse(ResponseEntity.notFound().build());
	}
}