package com.gerenciamento.tarefas.application.ports.out;

import com.gerenciamento.tarefas.domain.model.Tarefa;

import java.util.List;
import java.util.Optional;

public interface TarefaRepositoryPort {

	Tarefa salvar(Tarefa tarefa);

	Optional<Tarefa> buscarPorId(Long id);

	List<Tarefa> listar();

	void remover(Long id);
}
