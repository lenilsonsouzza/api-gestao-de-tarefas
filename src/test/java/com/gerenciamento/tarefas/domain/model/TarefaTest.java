package com.gerenciamento.tarefas.domain.model;

import com.gerenciamento.tarefas.domain.exception.SubtarefaNaoEncontradaException;
import com.gerenciamento.tarefas.domain.exception.TarefaNaoPodeSerConcluidaException;
import com.gerenciamento.tarefas.domain.exception.ValidacaoDominioException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TarefaTest {

	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-10T10:00:00Z"), ZoneOffset.UTC);
	private static final LocalDateTime AGORA = LocalDateTime.of(2026, 1, 10, 10, 0);

	private Tarefa tarefaComSubtarefas(StatusTarefa... statusSubtarefas) {
		Subtarefa[] subs = new Subtarefa[statusSubtarefas.length];
		for (int i = 0; i < statusSubtarefas.length; i++) {
			subs[i] = Subtarefa.restaurar((long) (i + 1), "sub " + i, statusSubtarefas[i]);
		}
		return Tarefa.restaurar(1L, "tarefa", "desc", StatusTarefa.PENDENTE, null, List.of(subs));
	}

	@Test
	void novaTarefaNasceComoPendenteSemDataConclusao() {
		Tarefa tarefa = Tarefa.nova("Titulo", "desc");

		assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
		assertThat(tarefa.getDataConclusao()).isNull();
	}

	@Test
	void tituloVazioOuNuloELancaValidacao() {
		assertThatThrownBy(() -> Tarefa.nova(" ", "d")).isInstanceOf(ValidacaoDominioException.class);
		assertThatThrownBy(() -> Tarefa.nova(null, "d")).isInstanceOf(ValidacaoDominioException.class);
	}

	@Test
	void statusNuloELancaValidacao() {
		Tarefa tarefa = Tarefa.nova("t", null);

		assertThatThrownBy(() -> tarefa.alterarStatus(null, CLOCK))
				.isInstanceOf(ValidacaoDominioException.class);
	}

	@Test
	void concluirSemSubtarefasDefineDataConclusao() {
		Tarefa tarefa = Tarefa.nova("t", null);

		tarefa.alterarStatus(StatusTarefa.CONCLUIDA, CLOCK);

		assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
		assertThat(tarefa.getDataConclusao()).isEqualTo(AGORA);
	}

	@Test
	void concluirComSubtarefaNaoConcluidaLancaExcecaoEMantemEstado() {
		Tarefa tarefa = tarefaComSubtarefas(StatusTarefa.CONCLUIDA, StatusTarefa.EM_ANDAMENTO);

		assertThatThrownBy(() -> tarefa.alterarStatus(StatusTarefa.CONCLUIDA, CLOCK))
				.isInstanceOf(TarefaNaoPodeSerConcluidaException.class);
		assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
		assertThat(tarefa.getDataConclusao()).isNull();
	}

	@Test
	void concluirComTodasSubtarefasConcluidasFunciona() {
		Tarefa tarefa = tarefaComSubtarefas(StatusTarefa.CONCLUIDA, StatusTarefa.CONCLUIDA);

		tarefa.alterarStatus(StatusTarefa.CONCLUIDA, CLOCK);

		assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
		assertThat(tarefa.getDataConclusao()).isEqualTo(AGORA);
	}

	@Test
	void sairDeConcluidaLimpaDataConclusao() {
		Tarefa tarefa = Tarefa.nova("t", null);
		tarefa.alterarStatus(StatusTarefa.CONCLUIDA, CLOCK);

		tarefa.alterarStatus(StatusTarefa.EM_ANDAMENTO, CLOCK);

		assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.EM_ANDAMENTO);
		assertThat(tarefa.getDataConclusao()).isNull();
	}

	@Test
	void dataConclusaoNulaEmPendenteEEmAndamento() {
		Tarefa tarefa = Tarefa.nova("t", null);

		tarefa.alterarStatus(StatusTarefa.EM_ANDAMENTO, CLOCK);
		assertThat(tarefa.getDataConclusao()).isNull();

		tarefa.alterarStatus(StatusTarefa.PENDENTE, CLOCK);
		assertThat(tarefa.getDataConclusao()).isNull();
	}

	@Test
	void restaurarIgnoraDataConclusaoQuandoNaoConcluida() {
		Tarefa tarefa = Tarefa.restaurar(1L, "t", null, StatusTarefa.EM_ANDAMENTO, AGORA, List.of());

		assertThat(tarefa.getDataConclusao()).isNull();
	}

	@Test
	void alterarSubtarefaNaoPropagaParaATarefa() {
		Tarefa tarefa = tarefaComSubtarefas(StatusTarefa.PENDENTE, StatusTarefa.PENDENTE);

		tarefa.alterarStatusSubtarefa(1L, StatusTarefa.CONCLUIDA);
		tarefa.alterarStatusSubtarefa(2L, StatusTarefa.CONCLUIDA);

		assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
		assertThat(tarefa.getDataConclusao()).isNull();
		assertThat(tarefa.getSubtarefas()).allMatch(Subtarefa::estaConcluida);
	}

	@Test
	void alterarSubtarefaInexistenteLancaExcecao() {
		Tarefa tarefa = tarefaComSubtarefas(StatusTarefa.PENDENTE);

		assertThatThrownBy(() -> tarefa.alterarStatusSubtarefa(99L, StatusTarefa.CONCLUIDA))
				.isInstanceOf(SubtarefaNaoEncontradaException.class);
	}

	@Test
	void adicionarERemoverSubtarefa() {
		Tarefa tarefa = tarefaComSubtarefas(StatusTarefa.CONCLUIDA);

		tarefa.adicionarSubtarefa("nova");
		assertThat(tarefa.getSubtarefas()).hasSize(2);
		assertThatThrownBy(() -> tarefa.alterarStatus(StatusTarefa.CONCLUIDA, CLOCK))
				.isInstanceOf(TarefaNaoPodeSerConcluidaException.class);

		tarefa.removerSubtarefa(1L);
		assertThat(tarefa.getSubtarefas()).hasSize(1);
	}

	@Test
	void removerSubtarefaInexistenteLancaExcecao() {
		Tarefa tarefa = Tarefa.nova("t", null);

		assertThatThrownBy(() -> tarefa.removerSubtarefa(5L))
				.isInstanceOf(SubtarefaNaoEncontradaException.class);
	}

	@Test
	void listaDeSubtarefasEImutavelParaFora() {
		Tarefa tarefa = Tarefa.nova("t", null);

		assertThatThrownBy(() -> tarefa.getSubtarefas().add(Subtarefa.nova("x")))
				.isInstanceOf(UnsupportedOperationException.class);
	}
}
