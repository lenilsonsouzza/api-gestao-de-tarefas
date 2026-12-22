package com.gerenciamento.tarefas.application.ports.in;

import com.gerenciamento.tarefas.domain.model.Tarefa;

public interface CriarTarefaUseCase {

	Tarefa criar(String titulo, String descricao);
}
