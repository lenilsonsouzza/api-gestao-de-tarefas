package com.gerenciamento.tarefas.domain.model;

import com.gerenciamento.tarefas.domain.exception.ValidacaoDominioException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubtarefaTest {

	@Test
	void novaSubtarefaNasceComoPendente() {
		Subtarefa subtarefa = Subtarefa.nova("sub");

		assertThat(subtarefa.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
		assertThat(subtarefa.estaConcluida()).isFalse();
	}

	@Test
	void tituloInvalidoLancaValidacao() {
		assertThatThrownBy(() -> Subtarefa.nova("")).isInstanceOf(ValidacaoDominioException.class);
		assertThatThrownBy(() -> Subtarefa.nova(null)).isInstanceOf(ValidacaoDominioException.class);
	}

	@Test
	void alterarStatusAtualizaEValidaNulo() {
		Subtarefa subtarefa = Subtarefa.nova("sub");

		subtarefa.alterarStatus(StatusTarefa.CONCLUIDA);
		assertThat(subtarefa.estaConcluida()).isTrue();

		assertThatThrownBy(() -> subtarefa.alterarStatus(null))
				.isInstanceOf(ValidacaoDominioException.class);
	}
}
