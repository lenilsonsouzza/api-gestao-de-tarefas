package com.gerenciamento.tarefas.domain.service;

import com.gerenciamento.tarefas.domain.model.StatusTarefa;
import com.gerenciamento.tarefas.domain.model.Subtarefa;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ConclusaoTarefaPolicyTest {

	private Subtarefa sub(StatusTarefa status) {
		return Subtarefa.restaurar(1L, "s", status);
	}

	@Test
	void semSubtarefasPodeConcluir() {
		assertThat(ConclusaoTarefaPolicy.podeConcluir(List.of())).isTrue();
	}

	@Test
	void todasConcluidasPodeConcluir() {
		assertThat(ConclusaoTarefaPolicy.podeConcluir(
				List.of(sub(StatusTarefa.CONCLUIDA), sub(StatusTarefa.CONCLUIDA)))).isTrue();
	}

	@Test
	void algumaPendenteOuEmAndamentoNaoPodeConcluir() {
		assertThat(ConclusaoTarefaPolicy.podeConcluir(
				List.of(sub(StatusTarefa.CONCLUIDA), sub(StatusTarefa.PENDENTE)))).isFalse();
		assertThat(ConclusaoTarefaPolicy.podeConcluir(
				List.of(sub(StatusTarefa.EM_ANDAMENTO)))).isFalse();
	}
}
