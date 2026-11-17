package com.unigym.app

/**
 * Dados de exemplo usados para POPULAR o banco (Firestore) pela primeira vez.
 * Quem usa e o Nuvem.semear() (pressione e segure a logo na tela de Login).
 *
 * Senhas aqui servem so para criar as contas de teste no Firebase Authentication.
 * Elas NAO sao gravadas no Firestore.
 */
object Semente {
    const val SENHA_PADRAO = "123456"

    val usuarios = listOf(
        // administrador e professores
        Usuario("Carlos Eduardo", "carlos@unifor.br", "admin", Papel.ADMIN, SENHA_PADRAO),
        Usuario("Marcelo Andrade", "marcelo@unifor.br", "professor", Papel.PROFESSOR, SENHA_PADRAO, detalhe = "Musculação"),
        Usuario("Ronaldo Silva", "ronaldo@unifor.br", "P1001", Papel.PROFESSOR, SENHA_PADRAO, detalhe = "Musculação"),
        Usuario("Isabela Lima", "isabela@unifor.br", "P1002", Papel.PROFESSOR, SENHA_PADRAO, detalhe = "Funcional"),
        // alunos
        Usuario("Nome do Usuário", "alunounifor@unifor.br", "123456", Papel.ALUNO, SENHA_PADRAO, detalhe = "Hipertrofia"),
        Usuario("Ana Clara", "anaclara@edu.unifor.br", "20261234", Papel.ALUNO, SENHA_PADRAO, detalhe = "Hipertrofia", idade = 22, peso = 62.5, altura = 1.65),
        Usuario("Mariana Costa", "mariana@edu.unifor.br", "20261904", Papel.ALUNO, SENHA_PADRAO, detalhe = "Emagrecimento", idade = 25, peso = 70.0, altura = 1.68),
        Usuario("Bruno Martins", "bruno@edu.unifor.br", "20264518", Papel.ALUNO, SENHA_PADRAO, detalhe = "Condicionamento", idade = 28, peso = 81.0, altura = 1.82),
        Usuario("Camila Rocha", "camila@edu.unifor.br", "20263309", Papel.ALUNO, SENHA_PADRAO, detalhe = "Emagrecimento", idade = 26, peso = 68.0, altura = 1.70),
        Usuario("Diego Alves", "diego@edu.unifor.br", "20269911", Papel.ALUNO, SENHA_PADRAO, detalhe = "Mobilidade", idade = 30, peso = 75.0, altura = 1.76),
        Usuario("Lucas Ferreira", "lucas@edu.unifor.br", "20261235", Papel.ALUNO, SENHA_PADRAO, detalhe = "Hipertrofia", idade = 24, peso = 78.0, altura = 1.78)
    )

    private val semana = AcademiaRepo.semana
    private fun horarios(vararg h: String) = semana.zip(h.toList())

    val professores = listOf(
        Professor("Ronaldo", "(85) 99999-0001", "ronaldo@unifor.br", horarios("14h - 18h", "08h - 12h", "14h - 18h", "—", "—", "—", "—")),
        Professor("Isabela", "(85) 99999-0002", "isabela@unifor.br", horarios("08h - 12h", "—", "08h - 12h", "14h - 18h", "14h - 18h", "—", "—")),
        Professor("Rayssa", "(85) 99999-0003", "rayssa@unifor.br", horarios("—", "14h - 18h", "—", "08h - 12h", "08h - 12h", "—", "—"))
    )
    val modalidades = listOf(
        Modalidade("Natação", "R$ 120,00/mês", horarios("14h - 18h", "08h - 12h", "14h - 18h", "—", "—", "✓", "—")),
        Modalidade("Pilates", "R$ 140,00/mês", horarios("08h - 12h", "14h - 18h", "08h - 12h", "14h - 18h", "—", "—", "—")),
        Modalidade("Corrida", "R$ 90,00/mês", horarios("06h - 08h", "—", "06h - 08h", "—", "06h - 08h", "✓", "—"))
    )
    val aparelhos = listOf(
        Aparelho("Máquina 01", "Cardio", "Bicicleta", true),
        Aparelho("Máquina 02", "Cardio", "Esteira", true),
        Aparelho("Máquina 03", "Força", null, true),
        Aparelho("Máquina 04", "Força", null, false)
    )

    val avisos = listOf(
        Aviso("Mensalidade", "Sua mensalidade está atrasada"),
        Aviso("CORRIDA BENEFICENTE JÁ COM DATA!", "Venha para a recepção da academia para fazer o pagamento da inscrição."),
        Aviso("CHEGOU A AULA DE JIU-JITSU!", "Agende agora aula de Jiu-Jitsu com o prof. André. Horários na recepção.")
    )

    // Aluno: pagamentos (3 "proximos" na tela Inicio e 4 na tela Transacoes)
    val pagamentosInicio = listOf(
        Pagamento("12 / 09", "Pagamento Mês", 0),
        Pagamento("12 / 10", "Pagamento Mês", 1),
        Pagamento("12 / 11", "Pagamento Mês", 2)
    )
    val transacoes = listOf("Setembro" to "R$ 80,00", "Agosto" to "R$ 80,00", "Julho" to "R$ 80,00", "Aula de Pilates" to "R$ 35,00")

    val treinosHoje = listOf(
        TreinoHoje("Treino 1", "Partes Trabalhadas: Peitos + Triceps", 30, 5),
        TreinoHoje("Treino 2", "Partes Trabalhadas: Costas + Biceps", 30, 5),
        TreinoHoje("Treino 3", "Partes Trabalhadas: Pernas + Ombros", 30, 5)
    )
    val dias = listOf(
        DiaTreino("Segunda-Feira", listOf("Exercicio 1", "Exercicio 2", "Exercicio 3", "Exercicio 4")),
        DiaTreino("Terça-Feira", listOf("Exercicio 1", "Exercicio 2", "Exercicio 3")),
        DiaTreino("Quarta-Feira", listOf("Exercicio 1", "Exercicio 2", "Exercicio 3", "Exercicio 4")),
        DiaTreino("Quinta-Feira", listOf("Exercicio 1", "Exercicio 2", "Exercicio 3")),
        DiaTreino("Sexta-Feira", listOf("Exercicio 1", "Exercicio 2", "Exercicio 3", "Exercicio 4"))
    )
    val realizados = 3
    val meta = 5

    /** Ficha (A, B, C) que o professor edita. Uma copia e criada para cada aluno. */
    fun ficha(): List<TreinoProf> = listOf(
        TreinoProf("Treino A", "Peito e Tríceps", mutableListOf(
            ExercicioProf("Supino Reto com Barra", "Aparelho Bancada #01", 4, 10, 60.0, 60),
            ExercicioProf("Supino Inclinado com Halteres", "Aparelho Bancada #02", 3, 12, 22.0, 60),
            ExercicioProf("Crossover Cabo Alto", "Aparelho Crossover #05", 4, 12, 25.0, 45),
            ExercicioProf("Tríceps Pulley Corda", "Aparelho Crossover #05", 4, 12, 30.0, 45))),
        TreinoProf("Treino B", "Costas e Bíceps", mutableListOf(
            ExercicioProf("Puxada Alta Pronada", "Aparelho Pulley #08", 4, 10, 55.0, 60),
            ExercicioProf("Remada Curvada com Barra", "Aparelho Barra #04", 4, 10, 50.0, 60),
            ExercicioProf("Rosca Direta no W", "Aparelho Banco #03", 4, 10, 24.0, 45))),
        TreinoProf("Treino C", "Pernas e Ombros", mutableListOf(
            ExercicioProf("Leg Press 45°", "Aparelho Leg Press #04", 4, 12, 160.0, 90),
            ExercicioProf("Agachamento Livre", "Aparelho Gaiola #02", 4, 10, 80.0, 90),
            ExercicioProf("Desenvolvimento Halteres", "Aparelho Banco #03", 4, 10, 20.0, 60)))
    )

    val treinosPadrao = listOf(
        ItemSimples("Hipertrofia Muscular", "Treino Padrão para hipertrofia"),
        ItemSimples("Emagrecimento", "Treino Padrão para emagrecimento"),
        ItemSimples("Foco em Cardio", "Treino Padrão com foco em cardio")
    )
    val horariosFuncionamento = listOf(
        ItemSimples("Segunda a sexta-feira", "Das 5:30 - 22:30"),
        ItemSimples("Sábado", "Das 5:30 - 22:30"),
        ItemSimples("Domingo", "Fechado")
    )

    /** Compromissos do professor "professor" (id do documento, professor). */
    val compromissos = listOf(
        Compromisso("1", 16, "08:00", "Avaliação física", "Mariana Souza", "Sala de avaliação"),
        Compromisso("2", 16, "10:30", "Personal Fit", "Gustavo Santos", "Área livre"),
        Compromisso("3", 16, "15:00", "Musculação", "Lucas Ferreira", "Sala 1"),
        Compromisso("4", 16, "17:00", "Funcional", "Beatriz Nunes", "Sala 2"),
        Compromisso("5", 14, "09:00", "Musculação", "Ana Clara", "Sala 1"),
        Compromisso("6", 15, "18:00", "Avaliação física", "Diego Alves", "Sala de avaliação")
    )
    val escala = listOf(
        EscalaDia("Segunda-feira", "07:00 - 12:00, 14:00 - 18:00"),
        EscalaDia("Terça-feira", "08:00 - 12:00, 14:00 - 19:00"),
        EscalaDia("Quarta-feira", "07:00 - 12:00, 14:00 - 18:00"),
        EscalaDia("Quinta-feira", "08:00 - 12:00, 14:00 - 19:00"),
        EscalaDia("Sexta-feira", "07:00 - 13:00"),
        EscalaDia("Sábado", "08:00 - 12:00"),
        EscalaDia("Domingo", "Folga", folga = true)
    )
}
