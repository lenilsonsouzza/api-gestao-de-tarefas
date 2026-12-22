package com.gerenciamento.tarefas.domain.model;

import com.gerenciamento.tarefas.domain.exception.SubtarefaNaoEncontradaException;
import com.gerenciamento.tarefas.domain.exception.TarefaNaoPodeSerConcluidaException;
import com.gerenciamento.tarefas.domain.exception.ValidacaoDominioException;
import com.gerenciamento.tarefas.domain.service.ConclusaoTarefaPolicy;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tarefa {

	private final Long id;
	private String titulo;
	private String descricao;
	private StatusTarefa status;
	private LocalDateTime dataConclusao;
	private final List<Subtarefa> subtarefas;

	private Tarefa(Long id, String titulo, String descricao, StatusTarefa status,
			LocalDateTime dataConclusao, List<Subtarefa> subtarefas) {
		validarTitulo(titulo);
		if (status == null) {
			throw new ValidacaoDominioException("O status da tarefa e obrigatorio");
		}
		this.id = id;
		this.titulo = titulo.trim();
		this.descricao = descricao;
		this.status = status;
		this.dataConclusao = status == StatusTarefa.CONCLUIDA ? dataConclusao : null;
		this.subtarefas = new ArrayList<>(subtarefas);
	}

	public static Tarefa nova(String titulo, String descricao) {
		return new Tarefa(null, titulo, descricao, StatusTarefa.PENDENTE, null, List.of());
	}

	public static Tarefa restaurar(Long id, String titulo, String descricao, StatusTarefa status,
			LocalDateTime dataConclusao, List<Subtarefa> subtarefas) {
		return new Tarefa(id, titulo, descricao, status, dataConclusao, subtarefas);
	}

	public void alterarStatus(StatusTarefa novoStatus, Clock clock) {
		if (novoStatus == null) {
			throw new ValidacaoDominioException("O status da tarefa e obrigatorio");
		}
		if (novoStatus == StatusTarefa.CONCLUIDA) {
			if (!ConclusaoTarefaPolicy.podeConcluir(subtarefas)) {
				throw new TarefaNaoPodeSerConcluidaException();
			}
			if (status != StatusTarefa.CONCLUIDA || dataConclusao == null) {
				dataConclusao = LocalDateTime.now(clock);
			}
		} else {
			dataConclusao = null;
		}
		status = novoStatus;
	}

	public void alterarDados(String novoTitulo, String novaDescricao) {
		validarTitulo(novoTitulo);
		this.titulo = novoTitulo.trim();
		this.descricao = novaDescricao;
	}

	public Subtarefa adicionarSubtarefa(String tituloSubtarefa) {
		Subtarefa subtarefa = Subtarefa.nova(tituloSubtarefa);
		subtarefas.add(subtarefa);
		return subtarefa;
	}

	public void removerSubtarefa(Long subtarefaId) {
		if (!subtarefas.remove(buscarSubtarefa(subtarefaId))) {
			throw new SubtarefaNaoEncontradaException(subtarefaId);
		}
	}

	public void alterarStatusSubtarefa(Long subtarefaId, StatusTarefa novoStatus) {
		buscarSubtarefa(subtarefaId).alterarStatus(novoStatus);
	}

	private Subtarefa buscarSubtarefa(Long subtarefaId) {
		return subtarefas.stream()
				.filter(s -> s.getId() != null && s.getId().equals(subtarefaId))
				.findFirst()
				.orElseThrow(() -> new SubtarefaNaoEncontradaException(subtarefaId));
	}

	private static void validarTitulo(String titulo) {
		if (titulo == null || titulo.isBlank()) {
			throw new ValidacaoDominioException("O titulo da tarefa e obrigatorio");
		}
	}

	public Long getId() {
		return id;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getDescricao() {
		return descricao;
	}

	public StatusTarefa getStatus() {
		return status;
	}

	public LocalDateTime getDataConclusao() {
		return dataConclusao;
	}

	public List<Subtarefa> getSubtarefas() {
		return Collections.unmodifiableList(subtarefas);
	}
}
