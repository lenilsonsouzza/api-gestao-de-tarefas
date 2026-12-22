package com.gerenciamento.tarefas.domain.exception;

public class TarefaNaoPodeSerConcluidaException extends DominioException {

	public TarefaNaoPodeSerConcluidaException() {
		super("A tarefa so pode ser concluida quando todas as subtarefas estiverem CONCLUIDAS");
	}
}
