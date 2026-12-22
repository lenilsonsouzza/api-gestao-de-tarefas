package com.gerenciamento.tarefas.application.usecase;

import com.gerenciamento.tarefas.application.ports.out.TarefaRepositoryPort;
import com.gerenciamento.tarefas.domain.exception.TarefaNaoEncontradaException;
import com.gerenciamento.tarefas.domain.exception.TarefaNaoPodeSerConcluidaException;
import com.gerenciamento.tarefas.domain.model.StatusTarefa;
import com.gerenciamento.tarefas.domain.model.Subtarefa;
import com.gerenciamento.tarefas.domain.model.Tarefa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TarefaServiceTest {

	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-10T10:00:00Z"), ZoneOffset.UTC);

	private InMemoryRepository repository;
	private TarefaService service;

	@BeforeEach
	void setUp() {
		repository = new InMemoryRepository();
		service = new TarefaService(repository, CLOCK);
	}

	@Test
	void criaTarefaPendente() {
		Tarefa tarefa = service.criar("t", "d");

		assertThat(tarefa.getId()).isNotNull();
		assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
	}

	@Test
	void naoConcluiTarefaComSubtarefaPendente() {
		Tarefa tarefa = service.criar("t", null);
		service.adicionarSubtarefa(tarefa.getId(), "sub");

		assertThatThrownBy(() -> service.alterarStatus(tarefa.getId(), StatusTarefa.CONCLUIDA))
				.isInstanceOf(TarefaNaoPodeSerConcluidaException.class);
	}

	@Test
	void fluxoCompletoConcluiELimpaDataAoReabrir() {
		Tarefa criada = service.criar("t", null);
		Tarefa comSub = service.adicionarSubtarefa(criada.getId(), "sub");
		Long subId = comSub.getSubtarefas().get(0).getId();

		Tarefa aposSub = service.alterarStatusSubtarefa(criada.getId(), subId, StatusTarefa.CONCLUIDA);
		assertThat(aposSub.getStatus()).isEqualTo(StatusTarefa.PENDENTE);

		Tarefa concluida = service.alterarStatus(criada.getId(), StatusTarefa.CONCLUIDA);
		assertThat(concluida.getDataConclusao()).isEqualTo(LocalDateTime.of(2026, 1, 10, 10, 0));

		Tarefa reaberta = service.alterarStatus(criada.getId(), StatusTarefa.EM_ANDAMENTO);
		assertThat(reaberta.getDataConclusao()).isNull();
	}

	@Test
	void tarefaInexistenteLancaExcecao() {
		assertThatThrownBy(() -> service.alterarStatus(99L, StatusTarefa.CONCLUIDA))
				.isInstanceOf(TarefaNaoEncontradaException.class);
		assertThatThrownBy(() -> service.adicionarSubtarefa(99L, "x"))
				.isInstanceOf(TarefaNaoEncontradaException.class);
	}

	private static class InMemoryRepository implements TarefaRepositoryPort {

		private final Map<Long, Tarefa> dados = new LinkedHashMap<>();
		private long proximoId = 1;
		private long proximoSubId = 1;

		@Override
		public Tarefa salvar(Tarefa tarefa) {
			Long id = tarefa.getId() != null ? tarefa.getId() : proximoId++;
			List<Subtarefa> subs = new ArrayList<>();
			for (Subtarefa s : tarefa.getSubtarefas()) {
				Long subId = s.getId() != null ? s.getId() : proximoSubId++;
				subs.add(Subtarefa.restaurar(subId, s.getTitulo(), s.getStatus()));
			}
			Tarefa persistida = Tarefa.restaurar(id, tarefa.getTitulo(), tarefa.getDescricao(),
					tarefa.getStatus(), tarefa.getDataConclusao(), subs);
			dados.put(id, persistida);
			return persistida;
		}

		@Override
		public Optional<Tarefa> buscarPorId(Long id) {
			return Optional.ofNullable(dados.get(id));
		}

		@Override
		public List<Tarefa> listar() {
			return new ArrayList<>(dados.values());
		}

		@Override
		public void remover(Long id) {
			dados.remove(id);
		}
	}
}
