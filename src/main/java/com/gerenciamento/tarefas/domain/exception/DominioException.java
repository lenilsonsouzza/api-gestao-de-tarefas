package com.gerenciamento.tarefas.domain.exception;

public abstract class DominioException extends RuntimeException {

	protected DominioException(String mensagem) {
		super(mensagem);
	}
}
