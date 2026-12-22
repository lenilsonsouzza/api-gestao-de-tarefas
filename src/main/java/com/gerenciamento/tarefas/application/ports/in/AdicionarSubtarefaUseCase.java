package com.gerenciamento.tarefas.application.ports.in;

import com.gerenciamento.tarefas.domain.model.Tarefa;

public interface AdicionarSubtarefaUseCase {

	Tarefa adicionarSubtarefa(Long tarefaId, String titulo);
}
