package com.gerenciamento.tarefas.domain.exception;

public class TarefaNaoEncontradaException extends DominioException {

	public TarefaNaoEncontradaException(Long id) {
		super("Tarefa nao encontrada: " + id);
	}
}
