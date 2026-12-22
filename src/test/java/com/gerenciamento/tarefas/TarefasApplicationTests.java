package com.gerenciamento.tarefas;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Disabled("Requer PostgreSQL/Testcontainers; sera reabilitado no Ciclo 2")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class TarefasApplicationTests {

	@Test
	void contextLoads() {
	}

}
