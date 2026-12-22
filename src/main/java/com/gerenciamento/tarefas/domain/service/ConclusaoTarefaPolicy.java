package com.gerenciamento.tarefas.domain.service;

import com.gerenciamento.tarefas.domain.model.Subtarefa;

import java.util.List;

public final class ConclusaoTarefaPolicy {

	private ConclusaoTarefaPolicy() {
	}

	public static boolean podeConcluir(List<Subtarefa> subtarefas) {
		return subtarefas.stream().allMatch(Subtarefa::estaConcluida);
	}
}
