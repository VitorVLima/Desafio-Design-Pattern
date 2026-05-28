package com.dio.desafio.service;

import com.dio.desafio.model.Cliente;
import com.dio.desafio.model.Endereco;
import com.dio.desafio.repository.ClienteRepository;
import com.dio.desafio.repository.EnderecoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteServiceImp implements ClienteService{

    private final ClienteRepository clienteRepository;
    private final EnderecoRepository enderecoRepository;
    private final ViaCepService viaCepService;

    public ClienteServiceImp(ClienteRepository clienteRepository,
                             EnderecoRepository enderecoRepository,
                             ViaCepService viaCepService){
        this.clienteRepository = clienteRepository;
        this.enderecoRepository = enderecoRepository;
        this.viaCepService = viaCepService;
    }

    @Override
    public List<Cliente> buscarTodos() {
        return clienteRepository.findAll();
    }

    @Override
    public Cliente buscarPorId(long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow( () -> new RuntimeException("Nenhum cliente encontrado"));
        return cliente;
    }

    @Override
    public Cliente salvar(Cliente cliente) {

        if (cliente.getId() != null && clienteRepository.existsById(cliente.getId())) {
            throw new RuntimeException("Cliente já existe");
        }

        Endereco endereco = buscarEnderecoViaCep(cliente);

        cliente.setEndereco(endereco);
        clienteRepository.save(cliente);
        return cliente;
    }

    @Override
    public Cliente atualizar(Long id, Cliente cliente) {
        Cliente clienteDb = buscarPorId(id);

        if (cliente.getEndereco() != null && cliente.getEndereco().getCep() != null) {
            Endereco endereco = buscarEnderecoViaCep(cliente);
            clienteDb.setEndereco(endereco);
        }

        clienteDb.setNome(cliente.getNome() != null ? cliente.getNome() : clienteDb.getNome());

        return clienteRepository.save(clienteDb);
    }

    @Override
    public void deletar(long id) {
        Cliente cliente = buscarPorId(id);

        clienteRepository.delete(cliente);
    }

    private Endereco buscarEnderecoViaCep(Cliente cliente){
        if (cliente.getEndereco() == null || cliente.getEndereco().getCep() == null || cliente.getEndereco().getCep().isEmpty()) {
            throw new RuntimeException("Nenhum CEP válido foi enviado");
        }

        return enderecoRepository.findById(cliente.getEndereco().getCep())
                .orElseGet(()-> {
                    Endereco novoEndereco = viaCepService.consultarCep(cliente.getEndereco().getCep());

                    if (novoEndereco == null || novoEndereco.getCep() == null) {
                        throw new RuntimeException("CEP inválido ou não encontrado na base do ViaCep");
                    }

                    enderecoRepository.save(novoEndereco);

                    return novoEndereco;
                });
    }
}
