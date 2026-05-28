package com.dio.desafio.service;

import com.dio.desafio.model.Cliente;
import org.springframework.stereotype.Service;

import java.util.List;

public interface ClienteService {

    List<Cliente> buscarTodos();

    Cliente buscarPorId(long id);

    Cliente salvar(Cliente cliente);

    Cliente atualizar(Long id, Cliente cliente);

    void deletar(long id);


}
