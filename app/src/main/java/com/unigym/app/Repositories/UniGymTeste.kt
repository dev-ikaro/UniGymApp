package com.unigym.app.data

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlin.coroutines.cancellation.CancellationException

// =====================================================================================
//  3. TESTE AUTOMÁTICO
//
//  Antes de rodar:
//   a) Firebase console > Authentication > Sign-in method > E-mail/senha: ATIVAR.
//   b) Firebase console > Firestore > Regras: colar o firestore.rules e PUBLICAR.
//   c) (Para a Parte 2) criar o primeiro admin à mão:
//        - Authentication > Adicionar usuário: e-mail "admin@unigym.app", senha à sua escolha.
//        - Copiar o "UID do usuário".
//        - Firestore > Iniciar coleção "usuarios" > ID do documento = esse UID, com os campos:
//            nome: "Admin"  (string)
//            papel: "ADMIN" (string)
//            ativo: true    (boolean)
//
//  Parte 1 (sempre roda): contas de aluno, perfil, avaliações e o que o aluno NÃO pode fazer.
//  Parte 2 (só com adminLogin/adminSenha): admin cria instrutor, vincula, cria modalidade;
//          instrutor monta "Dia 1 — Perna"; aluno vê o treino e marca exercício concluído.
//
//  Cada linha do log começa com OK ou FALHOU. Itens "(bloqueado)" são testes em que a
//  regra de segurança TINHA que negar o acesso — se aparecerem como FALHOU, a regra está aberta.
//  Pode rodar várias vezes: as contas de teste são reaproveitadas.
//  Contas criadas: 9990001 e 9990002 (alunos), 9990003 (instrutor), senha Unigym2026x.
// =====================================================================================

object UniGymTeste {

    private const val SENHA = "Unigym2026x"
    private const val MAT_ALUNO1 = "9990001"
    private const val MAT_ALUNO2 = "9990002"
    private const val MAT_INSTRUTOR = "9990003"

    private class Relatorio(private val log: (String) -> Unit) {
        var ok = 0
        var falhas = 0

        fun titulo(t: String) = log("===== $t =====")
        fun info(t: String) = log("        $t")

        suspend fun <T> etapa(nome: String, bloco: suspend () -> T): T? =
            try {
                val v = bloco()
                ok++
                log("OK      $nome")
                v
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                falhas++
                val codigo = (e as? FirebaseFirestoreException)?.code?.name ?: e.javaClass.simpleName
                log("FALHOU  $nome -> $codigo: ${e.message}")
                null
            }

        /** Passa só se o Firestore NEGAR (PERMISSION_DENIED). */
        suspend fun negado(nome: String, bloco: suspend () -> Any?) {
            try {
                bloco()
                falhas++
                log("FALHOU  $nome -> deveria ser bloqueado, mas passou")
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    ok++
                    log("OK      $nome (bloqueado)")
                } else {
                    falhas++
                    log("FALHOU  $nome -> erro inesperado ${e.code}: ${e.message}")
                }
            } catch (e: Exception) {
                falhas++
                log("FALHOU  $nome -> erro inesperado ${e.javaClass.simpleName}: ${e.message}")
            }
        }

        fun fim(): String {
            val s = "Resultado: $ok OK, $falhas falha(s)"
            log("===== $s =====")
            return s
        }
    }

    suspend fun rodar(
        context: Context,
        adminLogin: String? = null,
        adminSenha: String? = null,
        log: (String) -> Unit
    ): String {
        val r = Relatorio(log)
        val repo = UniGymRepo()
        repo.sair()

        // ---------------------------------------------------------------- Parte 1
        r.titulo("Parte 1 — aluno")
        val aluno2 = r.etapa("Criar/entrar aluno de teste 2 ($MAT_ALUNO2)") {
            repo.entrarOuCadastrarAluno(MAT_ALUNO2, SENHA, "Aluno Teste 2")
        }
        repo.sair()
        val aluno1 = r.etapa("Criar/entrar aluno de teste 1 ($MAT_ALUNO1)") {
            repo.entrarOuCadastrarAluno(MAT_ALUNO1, SENHA, "Aluno Teste 1")
        }
        if (aluno1 == null || aluno2 == null) {
            r.info("Sem as contas de teste não dá para seguir. Confira se E-mail/senha está ativo no Authentication.")
            return r.fim()
        }

        r.etapa("Aluno lê o próprio perfil") { repo.meuUsuario() ?: error("perfil não encontrado") }
        r.negado("Aluno lê o perfil de outro aluno") { repo.usuario(aluno2.id) }
        r.negado("Aluno se promove a ADMIN") {
            repo.db.collection(Colecoes.USUARIOS).document(aluno1.id).update("papel", "ADMIN").aguardar()
        }
        r.negado("Aluno muda o próprio status (ativo)") {
            repo.db.collection(Colecoes.USUARIOS).document(aluno1.id).update("ativo", false).aguardar()
        }
        r.etapa("Aluno atualiza o próprio telefone") { repo.atualizarMeuPerfil(telefone = "(85) 90000-0001") }
        r.etapa("Aluno registra avaliação física") {
            repo.adicionarAvaliacao(
                aluno1.id,
                AvaliacaoFisica(altura = 1.70, peso = 65.0, medidaBraco = 30.0, medidaPeito = 90.0, medidaCintura = 75.0)
            )
        }
        r.etapa("Aluno lista as próprias avaliações") {
            val lista = repo.avaliacoes(aluno1.id)
            r.info("${lista.size} avaliação(ões); IMC da última: ${lista.firstOrNull()?.imc()}")
        }
        r.negado("Aluno lê avaliações de outro aluno") { repo.avaliacoes(aluno2.id) }
        r.etapa("Aluno lista modalidades, aparelhos, professores e avisos") {
            r.info("${repo.modalidades().size} modalidade(s), ${repo.aparelhos().size} aparelho(s), " +
                    "${repo.professores().size} professor(es), ${repo.avisos().size} aviso(s)")
        }
        r.negado("Aluno cria modalidade") { repo.salvarModalidade(Modalidade(nome = "Teste indevido")) }
        r.negado("Aluno envia aviso") { repo.enviarAviso("Indevido", "Aluno não pode publicar") }
        r.negado("Aluno cria treino para si mesmo") {
            repo.criarTreino(Treino(alunoId = aluno1.id, instrutorId = aluno1.id, nome = "Indevido"))
        }
        r.negado("Aluno lista TODOS os treinos (sem filtro)") {
            repo.db.collection(Colecoes.TREINOS).get().aguardar()
        }
        r.negado("Aluno lista TODOS os usuários") { repo.todosUsuarios() }
        r.negado("Aluno cria vínculo com instrutor") { repo.vincular(aluno1.id, aluno1.id) }
        repo.sair()

        if (adminLogin.isNullOrBlank() || adminSenha.isNullOrBlank()) {
            r.info("Parte 2 pulada: passe adminLogin e adminSenha para testar admin e instrutor.")
            return r.fim()
        }

        // ---------------------------------------------------------------- Parte 2
        r.titulo("Parte 2 — admin")
        val admin = r.etapa("Admin entra") { repo.entrar(adminLogin, adminSenha) }
        if (admin == null || admin.papel != Papel.ADMIN) {
            r.info("Conta de admin não encontrada ou sem papel ADMIN no documento usuarios/{uid}.")
            repo.sair()
            return r.fim()
        }
        r.etapa("Admin lista todos os usuários") { r.info("${repo.todosUsuarios().size} usuário(s)") }
        val instrutor = r.etapa("Admin cria conta de instrutor ($MAT_INSTRUTOR)") {
            repo.criarContaPeloAdmin(context, MAT_INSTRUTOR, SENHA, "Instrutor Teste", Papel.INSTRUTOR,
                telefone = "(85) 90000-0003", especialidade = "Musculação")
        }
        if (instrutor == null) { repo.sair(); return r.fim() }
        r.etapa("Admin vincula instrutor ao aluno 1") { repo.vincular(instrutor.id, aluno1.id) }
        val modalidade = r.etapa("Admin cria modalidade") {
            repo.salvarModalidade(
                Modalidade(
                    nome = "Musculação (teste)", valorMensal = 0.0, ordem = 99,
                    horarios = listOf(
                        HorarioModalidade("Segunda", "06:00", "22:00"),
                        HorarioModalidade("Quarta", "06:00", "22:00")
                    )
                )
            )
        }
        r.etapa("Admin cadastra aparelho e exercício no catálogo") {
            val leg = repo.salvarAparelho(Aparelho(nome = "Leg Press (teste)", tipo = "Força"))
            repo.salvarExercicioCatalogo(Exercicio(nome = "Leg Press (teste)", tipo = "Perna", equipamentoIds = listOf(leg.id)))
        }
        r.etapa("Admin envia aviso") { repo.enviarAviso("Aviso de teste", "Gerado pelo UniGymTeste") }
        repo.sair()

        r.titulo("Parte 2 — instrutor")
        r.etapa("Instrutor entra") { repo.entrar(MAT_INSTRUTOR, SENHA) }
        r.etapa("Instrutor vê os alunos vinculados") {
            r.info("Alunos: " + repo.alunosDoInstrutor(instrutor.id).joinToString { it.nome })
        }
        r.etapa("Instrutor lê o perfil do aluno vinculado") { repo.usuario(aluno1.id) ?: error("não encontrado") }
        r.negado("Instrutor lê aluno NÃO vinculado") { repo.usuario(aluno2.id) }
        r.etapa("Instrutor define a própria escala") {
            repo.salvarEscala(Escala(instrutorId = instrutor.id, dia = "Segunda", horaInicio = "08:00", horaTermino = "12:00"))
        }
        val treino = r.etapa("Instrutor cria \"Dia 1 — Perna\" para o aluno 1") {
            repo.criarTreino(Treino(alunoId = aluno1.id, instrutorId = instrutor.id, nome = "Dia 1 — Perna", ordem = 1))
        }
        if (treino != null) {
            r.etapa("Instrutor adiciona a sequência de exercícios") {
                repo.salvarExercicio(treino.id, TreinoExercicio(nome = "Agachamento livre", series = 4, repeticoes = 10, carga = 40.0, descanso = 90, ordem = 1))
                repo.salvarExercicio(treino.id, TreinoExercicio(nome = "Leg press", series = 4, repeticoes = 12, carga = 120.0, descanso = 90, ordem = 2))
                repo.salvarExercicio(treino.id, TreinoExercicio(nome = "Cadeira extensora", series = 3, repeticoes = 15, carga = 35.0, descanso = 60, ordem = 3))
            }
        }
        r.negado("Instrutor cria treino para aluno NÃO vinculado") {
            repo.criarTreino(Treino(alunoId = aluno2.id, instrutorId = instrutor.id, nome = "Indevido"))
        }
        r.negado("Instrutor envia aviso") { repo.enviarAviso("Indevido", "Só o admin publica") }
        repo.sair()

        r.titulo("Parte 2 — aluno vê o treino")
        r.etapa("Aluno 1 entra") { repo.entrar(MAT_ALUNO1, SENHA) }
        val treinos = r.etapa("Aluno vê os próprios treinos") {
            repo.treinosDoAluno(aluno1.id).also { lista -> r.info("Treinos: " + lista.joinToString { it.nome }) }
        }
        val dia = treinos?.firstOrNull()
        if (dia != null) {
            val exercicios = r.etapa("Aluno vê a sequência de \"${dia.nome}\"") {
                repo.exerciciosDoTreino(dia.id).also { lista ->
                    lista.forEach { r.info("${it.ordem}. ${it.nome} — ${it.series}x${it.repeticoes}, ${it.carga} kg") }
                }
            }
            val primeiro = exercicios?.firstOrNull()
            if (primeiro != null) {
                r.etapa("Aluno marca exercício como concluído") { repo.marcarConcluido(dia.id, primeiro.id, true) }
                r.negado("Aluno altera a carga do exercício") {
                    repo.salvarExercicio(dia.id, primeiro.copy(carga = 999.0))
                }
            }
        }
        if (modalidade != null) {
            r.etapa("Aluno se matricula na modalidade") { repo.matricular(aluno1.id, modalidade.id) }
            r.etapa("Aluno vê as próprias matrículas") { r.info("${repo.matriculasDo(aluno1.id).size} matrícula(s)") }
        }
        repo.sair()

        return r.fim()
    }
}
