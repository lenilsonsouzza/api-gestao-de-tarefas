package com.gerenciamento.tarefas.domain.exception;

public class SubtarefaNaoEncontradaException extends DominioException {

	public SubtarefaNaoEncontradaException(Long id) {
		super("Subtarefa nao encontrada: " + id);
	}
}
