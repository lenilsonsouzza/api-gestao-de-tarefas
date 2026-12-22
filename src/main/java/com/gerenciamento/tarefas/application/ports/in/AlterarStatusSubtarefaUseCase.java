package com.gerenciamento.tarefas.application.ports.in;

import com.gerenciamento.tarefas.domain.model.StatusTarefa;
import com.gerenciamento.tarefas.domain.model.Tarefa;

public interface AlterarStatusSubtarefaUseCase {

	Tarefa alterarStatusSubtarefa(Long tarefaId, Long subtarefaId, StatusTarefa novoStatus);
}
