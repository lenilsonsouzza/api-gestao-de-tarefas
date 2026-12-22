package com.gerenciamento.tarefas.application.ports.in;

import com.gerenciamento.tarefas.domain.model.StatusTarefa;
import com.gerenciamento.tarefas.domain.model.Tarefa;

public interface AlterarStatusTarefaUseCase {

	Tarefa alterarStatus(Long tarefaId, StatusTarefa novoStatus);
}
