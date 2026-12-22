package com.gerenciamento.tarefas.domain.model;

import com.gerenciamento.tarefas.domain.exception.ValidacaoDominioException;

public class Subtarefa {

	private final Long id;
	private final String titulo;
	private StatusTarefa status;

	private Subtarefa(Long id, String titulo, StatusTarefa status) {
		if (titulo == null || titulo.isBlank()) {
			throw new ValidacaoDominioException("O titulo da subtarefa e obrigatorio");
		}
		if (status == null) {
			throw new ValidacaoDominioException("O status da subtarefa e obrigatorio");
		}
		this.id = id;
		this.titulo = titulo.trim();
		this.status = status;
	}

	public static Subtarefa nova(String titulo) {
		return new Subtarefa(null, titulo, StatusTarefa.PENDENTE);
	}

	public static Subtarefa restaurar(Long id, String titulo, StatusTarefa status) {
		return new Subtarefa(id, titulo, status);
	}

	public void alterarStatus(StatusTarefa novoStatus) {
		if (novoStatus == null) {
			throw new ValidacaoDominioException("O status da subtarefa e obrigatorio");
		}
		this.status = novoStatus;
	}

	public boolean estaConcluida() {
		return status == StatusTarefa.CONCLUIDA;
	}

	public Long getId() {
		return id;
	}

	public String getTitulo() {
		return titulo;
	}

	public StatusTarefa getStatus() {
		return status;
	}
}
