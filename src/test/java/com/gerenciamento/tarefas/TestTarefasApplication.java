package com.gerenciamento.tarefas;

import org.springframework.boot.SpringApplication;

public class TestTarefasApplication {

	public static void main(String[] args) {
		SpringApplication.from(TarefasApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
