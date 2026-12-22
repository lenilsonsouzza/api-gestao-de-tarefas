package com.gerenciamento.tarefas.application.usecase;

import com.gerenciamento.tarefas.application.ports.in.AdicionarSubtarefaUseCase;
import com.gerenciamento.tarefas.application.ports.in.AlterarStatusSubtarefaUseCase;
import com.gerenciamento.tarefas.application.ports.in.AlterarStatusTarefaUseCase;
import com.gerenciamento.tarefas.application.ports.in.CriarTarefaUseCase;
import com.gerenciamento.tarefas.application.ports.out.TarefaRepositoryPort;
import com.gerenciamento.tarefas.domain.exception.TarefaNaoEncontradaException;
import com.gerenciamento.tarefas.domain.model.StatusTarefa;
import com.gerenciamento.tarefas.domain.model.Tarefa;

import java.time.Clock;

public class TarefaService implements CriarTarefaUseCase, AlterarStatusTarefaUseCase,
		AdicionarSubtarefaUseCase, AlterarStatusSubtarefaUseCase {

	private final TarefaRepositoryPort repository;
	private final Clock clock;

	public TarefaService(TarefaRepositoryPort repository, Clock clock) {
		this.repository = repository;
		this.clock = clock;
	}

	@Override
	public Tarefa criar(String titulo, String descricao) {
		return repository.salvar(Tarefa.nova(titulo, descricao));
	}

	@Override
	public Tarefa alterarStatus(Long tarefaId, StatusTarefa novoStatus) {
		Tarefa tarefa = buscar(tarefaId);
		tarefa.alterarStatus(novoStatus, clock);
		return repository.salvar(tarefa);
	}

	@Override
	public Tarefa adicionarSubtarefa(Long tarefaId, String titulo) {
		Tarefa tarefa = buscar(tarefaId);
		tarefa.adicionarSubtarefa(titulo);
		return repository.salvar(tarefa);
	}

	@Override
	public Tarefa alterarStatusSubtarefa(Long tarefaId, Long subtarefaId, StatusTarefa novoStatus) {
		Tarefa tarefa = buscar(tarefaId);
		tarefa.alterarStatusSubtarefa(subtarefaId, novoStatus);
		return repository.salvar(tarefa);
	}

	private Tarefa buscar(Long tarefaId) {
		return repository.buscarPorId(tarefaId)
				.orElseThrow(() -> new TarefaNaoEncontradaException(tarefaId));
	}
}
