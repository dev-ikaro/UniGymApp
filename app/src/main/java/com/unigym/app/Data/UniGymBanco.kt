//package com.unigym.app.data
//
///*
// * UniGym — camada de banco (Firebase Auth + Cloud Firestore) em UM arquivo.
// *
// * O que tem aqui:
// *   1. Modelos (data classes) de cada coleção, seguindo o modelo ER revisado (sem pagamento).
// *   2. UniGymRepo: todas as leituras e gravações, com funções "suspend".
// *   3. UniGymTeste: roda um roteiro que testa o banco E as regras de segurança.
// *
// * Dependências (no app/build.gradle.kts):
// *   implementation(platform("com.google.firebase:firebase-bom:33.16.0"))
// *   implementation("com.google.firebase:firebase-auth")
// *   implementation("com.google.firebase:firebase-firestore")
// *   implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")   // lifecycleScope + coroutines
// *
// * Como testar (resumo; detalhes no fim do arquivo, em UniGymTeste):
// *   - Publique o firestore.rules no console (Firestore > Regras).
// *   - Numa Activity:
// *       lifecycleScope.launch {
// *           UniGymTeste.rodar(this@MainActivity, adminLogin = "admin", adminSenha = "SuaSenha1") {
// *               Log.d("UNIGYM", it)
// *           }
// *       }
// *   - Veja o resultado no Logcat filtrando por "UNIGYM".
// */
//
//import android.content.Context
//import com.google.android.gms.tasks.Task
//import com.google.firebase.FirebaseApp
//import com.google.firebase.Timestamp
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.auth.FirebaseAuthUserCollisionException
//import com.google.firebase.firestore.DocumentId
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.firebase.firestore.FirebaseFirestoreException
//import com.google.firebase.firestore.Query
//import com.google.firebase.firestore.ServerTimestamp
//import kotlinx.coroutines.suspendCancellableCoroutine
//import kotlin.coroutines.cancellation.CancellationException
//import kotlin.coroutines.resume
//import kotlin.coroutines.resumeWithException
//
//// =====================================================================================
////  1. MODELOS
////  Todos os campos têm valor padrão: o Firestore precisa disso para converter (toObject).
////  O campo com @DocumentId recebe o ID do documento e NÃO é gravado como campo.
//// =====================================================================================
//
//enum class Papel { ALUNO, INSTRUTOR, ADMIN }
//
///** usuarios/{uid} — Usuario, Aluno, Instrutor e Admin. O ID é o uid do Firebase Auth. */
//data class Usuario(
//    @DocumentId val id: String = "",
//    val nome: String = "",
//    val email: String = "",
//    val matricula: String = "",
//    val papel: Papel = Papel.ALUNO,
//    val telefone: String = "",
//    val ativo: Boolean = true,
//    val avisosLidos: List<String> = emptyList(),
//    @ServerTimestamp val criadoEm: Timestamp? = null
//)
//
///** usuarios/{uid}/avaliacoes/{id} — AvaliacaoFisica (histórico para a tela Evolução). */
//data class AvaliacaoFisica(
//    @DocumentId val id: String = "",
//    @ServerTimestamp val data: Timestamp? = null,
//    val altura: Double? = null,         // metros
//    val peso: Double? = null,           // kg
//    val medidaBraco: Double? = null,    // cm
//    val medidaPeito: Double? = null,    // cm
//    val medidaCintura: Double? = null   // cm
//) {
//    fun imc(): Double? {
//        val a = altura ?: return null
//        val p = peso ?: return null
//        return if (a > 0) p / (a * a) else null
//    }
//}
//
///** professores/{uid} — perfil público do instrutor (tela Professores). Mesmo uid do usuário. */
//data class Professor(
//    @DocumentId val id: String = "",
//    val nome: String = "",
//    val telefone: String = "",
//    val email: String = "",
//    val especialidade: String = ""
//)
//
///** escala/{instrutorId_dia} — DisponibilidadeInstrutor. */
//data class Escala(
//    @DocumentId val id: String = "",
//    val instrutorId: String = "",
//    val dia: String = "",              // "Segunda", "Terça"...
//    val horaInicio: String = "",       // "08:00"
//    val horaTermino: String = "",      // "12:00"
//    val folga: Boolean = false
//)
//
///** vinculos/{instrutorId_alunoId} — InstrutorAluno. */
//data class Vinculo(
//    @DocumentId val id: String = "",
//    val instrutorId: String = "",
//    val alunoId: String = "",
//    @ServerTimestamp val desde: Timestamp? = null
//)
//
///** Item da lista de horários de uma modalidade — ModalidadeHorario + Horario. */
//data class HorarioModalidade(
//    val dia: String = "",
//    val horaInicio: String = "",
//    val horaTermino: String = ""
//)
//
///** modalidades/{id} — Modalidade. */
//data class Modalidade(
//    @DocumentId val id: String = "",
//    val nome: String = "",
//    val valorMensal: Double = 0.0,
//    val horarios: List<HorarioModalidade> = emptyList(),
//    val ordem: Int = 0
//)
//
///** matriculas/{alunoId_modalidadeId} — MatriculaModalidade. */
//data class Matricula(
//    @DocumentId val id: String = "",
//    val alunoId: String = "",
//    val modalidadeId: String = "",
//    @ServerTimestamp val dataInicio: Timestamp? = null,
//    val ativa: Boolean = true
//)
//
///** treinos/{id} — Treino. Um documento por dia de treino ("Dia 1 — Perna"). */
//data class Treino(
//    @DocumentId val id: String = "",
//    val alunoId: String = "",
//    val instrutorId: String = "",
//    val nome: String = "",
//    val ordem: Int = 0,
//    val anotacoes: String = ""
//)
//
///** treinos/{treinoId}/exercicios/{id} — TreinoExercicio (a sequência do dia). */
//data class TreinoExercicio(
//    @DocumentId val id: String = "",
//    val exercicioId: String = "",
//    val nome: String = "",
//    val series: Int = 0,
//    val repeticoes: Int = 0,
//    val carga: Double = 0.0,            // kg
//    val descanso: Int = 0,              // segundos
//    val ordem: Int = 0,
//    val concluido: Boolean = false
//)
//
///** exercicios/{id} — Exercicio + ExercicioEquipamento (lista de IDs de aparelhos). */
//data class Exercicio(
//    @DocumentId val id: String = "",
//    val nome: String = "",
//    val descricao: String = "",
//    val tipo: String = "",
//    val equipamentoIds: List<String> = emptyList()
//)
//
///** aparelhos/{id} — Equipamento. */
//data class Aparelho(
//    @DocumentId val id: String = "",
//    val nome: String = "",
//    val tipo: String = "",
//    val subtipo: String = "",
//    val disponivel: Boolean = true
//)
//
///** avisos/{id} — Aviso. Só o admin publica. */
//data class Aviso(
//    @DocumentId val id: String = "",
//    val titulo: String = "",
//    val mensagem: String = "",
//    val autorId: String = "",
//    @ServerTimestamp val criadoEm: Timestamp? = null
//)
//
///** compromissos/{id} — agenda do instrutor. */
//data class Compromisso(
//    @DocumentId val id: String = "",
//    val instrutorId: String = "",
//    val alunoId: String = "",
//    val data: Timestamp? = null,
//    val tipo: String = "",
//    val local: String = "",
//    val status: String = "",            // "", "andamento", "concluida"
//    val obs: String = ""
//)
//
///** Nomes das coleções em um lugar só (decisão 14: padronizar nomes). */
//object Colecoes {
//    const val USUARIOS = "usuarios"
//    const val AVALIACOES = "avaliacoes"          // subcoleção de usuarios
//    const val PROFESSORES = "professores"
//    const val ESCALA = "escala"
//    const val VINCULOS = "vinculos"
//    const val MODALIDADES = "modalidades"
//    const val MATRICULAS = "matriculas"
//    const val TREINOS = "treinos"
//    const val EXERCICIOS_TREINO = "exercicios"   // subcoleção de treinos
//    const val EXERCICIOS = "exercicios"
//    const val APARELHOS = "aparelhos"
//    const val AVISOS = "avisos"
//    const val COMPROMISSOS = "compromissos"
//}
//
//// =====================================================================================
////  2. REPOSITÓRIO
//// =====================================================================================
//
///** Espera uma Task do Firebase dentro de uma coroutine (sem dependência extra). */
//suspend fun <T> Task<T>.aguardar(): T = suspendCancellableCoroutine { cont ->
//    addOnCompleteListener { t ->
//        if (t.isSuccessful) cont.resume(t.result)
//        else cont.resumeWithException(t.exception ?: RuntimeException("Falha no Firebase"))
//    }
//}
//
//class UniGymRepo(
//    val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
//    val auth: FirebaseAuth = FirebaseAuth.getInstance()
//) {
//    companion object {
//        /** Login por matrícula vira e-mail interno: "2526133" -> "2526133@unigym.app". */
//        const val DOMINIO = "@unigym.app"
//
//        fun emailDe(login: String): String {
//            val l = login.trim().lowercase()
//            return if (l.contains('@')) l else l + DOMINIO
//        }
//    }
//
//    private fun usuarios() = db.collection(Colecoes.USUARIOS)
//
//    val uidAtual: String? get() = auth.currentUser?.uid
//
//    private fun uidObrigatorio(): String =
//        uidAtual ?: throw IllegalStateException("Nenhum usuário logado")
//
//    // ---------------- Login e cadastro ----------------
//
//    /** Entra com matrícula (ou e-mail) e senha. Devolve o usuário do banco. */
//    suspend fun entrar(login: String, senha: String): Usuario {
//        auth.signInWithEmailAndPassword(emailDe(login), senha).aguardar()
//        val u = meuUsuario()
//        if (u == null) { auth.signOut(); throw IllegalStateException("Usuário sem cadastro no banco") }
//        if (!u.ativo) { auth.signOut(); throw IllegalStateException("Usuário desativado") }
//        return u
//    }
//
//    fun sair() = auth.signOut()
//
//    /**
//     * Cadastro feito pelo próprio aluno (tela de cadastro).
//     * As regras só deixam criar a PRÓPRIA conta e sempre como ALUNO.
//     */
//    suspend fun cadastrarAluno(matricula: String, senha: String, nome: String, email: String = ""): Usuario {
//        val r = auth.createUserWithEmailAndPassword(emailDe(matricula), senha).aguardar()
//        val uid = r.user?.uid ?: throw IllegalStateException("Conta criada sem uid")
//        val u = Usuario(
//            nome = nome,
//            email = email.ifBlank { emailDe(matricula) },
//            matricula = matricula.trim(),
//            papel = Papel.ALUNO
//        )
//        usuarios().document(uid).set(u).aguardar()
//        return u.copy(id = uid)
//    }
//
//    /** Entra; se a conta ainda não existe, cadastra como aluno. Útil para dados de teste. */
//    suspend fun entrarOuCadastrarAluno(matricula: String, senha: String, nome: String): Usuario =
//        try {
//            cadastrarAluno(matricula, senha, nome)
//        } catch (e: FirebaseAuthUserCollisionException) {
//            auth.signInWithEmailAndPassword(emailDe(matricula), senha).aguardar()
//            meuUsuario() ?: run {
//                val u = Usuario(nome = nome, email = emailDe(matricula), matricula = matricula, papel = Papel.ALUNO)
//                usuarios().document(uidObrigatorio()).set(u).aguardar()
//                u.copy(id = uidObrigatorio())
//            }
//        }
//
//    /**
//     * O admin cria a conta de OUTRA pessoa (ex.: instrutor) sem ser deslogado.
//     * Usa uma segunda instância do Firebase só para o cadastro no Auth.
//     * Se a conta já existir no Auth, só atualiza o documento.
//     */
//    suspend fun criarContaPeloAdmin(
//        context: Context, login: String, senha: String, nome: String, papel: Papel,
//        telefone: String = "", especialidade: String = ""
//    ): Usuario {
//        val principal = FirebaseApp.getInstance()
//        val secundario = FirebaseApp.getApps(context).firstOrNull { it.name == "cadastro" }
//            ?: FirebaseApp.initializeApp(context, principal.options, "cadastro")
//        val auth2 = FirebaseAuth.getInstance(secundario)
//        val email = emailDe(login)
//        val uidOuNulo: String? = try {
//            auth2.createUserWithEmailAndPassword(email, senha).aguardar().user?.uid
//        } catch (e: FirebaseAuthUserCollisionException) {
//            auth2.signInWithEmailAndPassword(email, senha).aguardar().user?.uid
//        }
//        val uid = uidOuNulo ?: throw IllegalStateException("Não foi possível obter o uid da nova conta")
//        auth2.signOut()
//
//        val u = Usuario(nome = nome, email = email, matricula = login.trim(), papel = papel, telefone = telefone)
//        usuarios().document(uid).set(u).aguardar()   // regra: só admin cria conta de outra pessoa
//        if (papel == Papel.INSTRUTOR) {
//            db.collection(Colecoes.PROFESSORES).document(uid)
//                .set(Professor(nome = nome, telefone = telefone, email = email, especialidade = especialidade))
//                .aguardar()
//        }
//        return u.copy(id = uid)
//    }
//
//    // ---------------- Usuários ----------------
//
//    suspend fun meuUsuario(): Usuario? = usuario(uidObrigatorio())
//
//    suspend fun usuario(uid: String): Usuario? =
//        usuarios().document(uid).get().aguardar().toObject(Usuario::class.java)
//
//    /** O usuário só muda nome e telefone; papel, ativo e matrícula só o admin muda. */
//    suspend fun atualizarMeuPerfil(nome: String? = null, telefone: String? = null) {
//        val campos = mutableMapOf<String, Any>()
//        if (nome != null) campos["nome"] = nome
//        if (telefone != null) campos["telefone"] = telefone
//        if (campos.isNotEmpty()) usuarios().document(uidObrigatorio()).update(campos).aguardar()
//    }
//
//    /** Só admin. */
//    suspend fun todosUsuarios(): List<Usuario> =
//        usuarios().get().aguardar().toObjects(Usuario::class.java).sortedBy { it.nome }
//
//    /** Só admin. */
//    suspend fun definirPapelEAtivo(uid: String, papel: Papel? = null, ativo: Boolean? = null) {
//        val campos = mutableMapOf<String, Any>()
//        if (papel != null) campos["papel"] = papel.name
//        if (ativo != null) campos["ativo"] = ativo
//        if (campos.isNotEmpty()) usuarios().document(uid).update(campos).aguardar()
//    }
//
//    suspend fun marcarAvisosLidos(ids: List<String>) {
//        if (ids.isEmpty()) return
//        usuarios().document(uidObrigatorio())
//            .update("avisosLidos", com.google.firebase.firestore.FieldValue.arrayUnion(*ids.toTypedArray()))
//            .aguardar()
//    }
//
//    // ---------------- Avaliação física ----------------
//
//    suspend fun adicionarAvaliacao(alunoId: String, a: AvaliacaoFisica): String {
//        val ref = usuarios().document(alunoId).collection(Colecoes.AVALIACOES).document()
//        ref.set(a).aguardar()
//        return ref.id
//    }
//
//    /** Mais recente primeiro. */
//    suspend fun avaliacoes(alunoId: String): List<AvaliacaoFisica> =
//        usuarios().document(alunoId).collection(Colecoes.AVALIACOES)
//            .orderBy("data", Query.Direction.DESCENDING)
//            .get().aguardar().toObjects(AvaliacaoFisica::class.java)
//
//    // ---------------- Vínculo instrutor-aluno ----------------
//
//    /** Só admin. */
//    suspend fun vincular(instrutorId: String, alunoId: String) {
//        db.collection(Colecoes.VINCULOS).document("${instrutorId}_$alunoId")
//            .set(Vinculo(instrutorId = instrutorId, alunoId = alunoId)).aguardar()
//    }
//
//    /** Só admin. */
//    suspend fun desvincular(instrutorId: String, alunoId: String) {
//        db.collection(Colecoes.VINCULOS).document("${instrutorId}_$alunoId").delete().aguardar()
//    }
//
//    /** Alunos vinculados ao instrutor (tela Meus Alunos). */
//    suspend fun alunosDoInstrutor(instrutorId: String): List<Usuario> {
//        val vinculos = db.collection(Colecoes.VINCULOS)
//            .whereEqualTo("instrutorId", instrutorId)
//            .get().aguardar().toObjects(Vinculo::class.java)
//        return vinculos.mapNotNull { usuario(it.alunoId) }.sortedBy { it.nome }
//    }
//
//    // ---------------- Professores e escala ----------------
//
//    suspend fun professores(): List<Professor> =
//        db.collection(Colecoes.PROFESSORES).get().aguardar().toObjects(Professor::class.java).sortedBy { it.nome }
//
//    suspend fun escalaDo(instrutorId: String): List<Escala> =
//        db.collection(Colecoes.ESCALA).whereEqualTo("instrutorId", instrutorId)
//            .get().aguardar().toObjects(Escala::class.java)
//
//    suspend fun salvarEscala(e: Escala) {
//        db.collection(Colecoes.ESCALA).document("${e.instrutorId}_${e.dia}").set(e).aguardar()
//    }
//
//    // ---------------- Modalidades e matrículas ----------------
//
//    suspend fun modalidades(): List<Modalidade> =
//        db.collection(Colecoes.MODALIDADES).orderBy("ordem")
//            .get().aguardar().toObjects(Modalidade::class.java)
//
//    /** Só admin. Cria (id vazio) ou atualiza. */
//    suspend fun salvarModalidade(m: Modalidade): Modalidade {
//        val col = db.collection(Colecoes.MODALIDADES)
//        val ref = if (m.id.isBlank()) col.document() else col.document(m.id)
//        ref.set(m).aguardar()
//        return m.copy(id = ref.id)
//    }
//
//    /** Decisão 10: o aluno pode estar em várias modalidades ao mesmo tempo. */
//    suspend fun matricular(alunoId: String, modalidadeId: String) {
//        db.collection(Colecoes.MATRICULAS).document("${alunoId}_$modalidadeId")
//            .set(Matricula(alunoId = alunoId, modalidadeId = modalidadeId)).aguardar()
//    }
//
//    suspend fun matriculasDo(alunoId: String): List<Matricula> =
//        db.collection(Colecoes.MATRICULAS).whereEqualTo("alunoId", alunoId)
//            .get().aguardar().toObjects(Matricula::class.java)
//
//    // ---------------- Treinos ----------------
//
//    /** Treinos do aluno (Dia 1, Dia 2...). Ordenado no app para não exigir índice composto. */
//    suspend fun treinosDoAluno(alunoId: String): List<Treino> =
//        db.collection(Colecoes.TREINOS).whereEqualTo("alunoId", alunoId)
//            .get().aguardar().toObjects(Treino::class.java).sortedBy { it.ordem }
//
//    suspend fun treinosDoInstrutor(instrutorId: String): List<Treino> =
//        db.collection(Colecoes.TREINOS).whereEqualTo("instrutorId", instrutorId)
//            .get().aguardar().toObjects(Treino::class.java).sortedBy { it.ordem }
//
//    /** Só o instrutor vinculado ao aluno (decisão 11). Cria (id vazio) ou atualiza. */
//    suspend fun criarTreino(t: Treino): Treino {
//        val col = db.collection(Colecoes.TREINOS)
//        val ref = if (t.id.isBlank()) col.document() else col.document(t.id)
//        ref.set(t).aguardar()
//        return t.copy(id = ref.id)
//    }
//
//    suspend fun excluirTreino(treinoId: String) {
//        db.collection(Colecoes.TREINOS).document(treinoId).delete().aguardar()
//    }
//
//    suspend fun exerciciosDoTreino(treinoId: String): List<TreinoExercicio> =
//        db.collection(Colecoes.TREINOS).document(treinoId).collection(Colecoes.EXERCICIOS_TREINO)
//            .orderBy("ordem").get().aguardar().toObjects(TreinoExercicio::class.java)
//
//    /** Só o instrutor do treino. Cria (id vazio) ou atualiza. */
//    suspend fun salvarExercicio(treinoId: String, e: TreinoExercicio): TreinoExercicio {
//        val col = db.collection(Colecoes.TREINOS).document(treinoId).collection(Colecoes.EXERCICIOS_TREINO)
//        val ref = if (e.id.isBlank()) col.document() else col.document(e.id)
//        ref.set(e).aguardar()
//        return e.copy(id = ref.id)
//    }
//
//    /** O aluno só pode mudar o campo "concluido". */
//    suspend fun marcarConcluido(treinoId: String, exercicioId: String, concluido: Boolean) {
//        db.collection(Colecoes.TREINOS).document(treinoId)
//            .collection(Colecoes.EXERCICIOS_TREINO).document(exercicioId)
//            .update("concluido", concluido).aguardar()
//    }
//
//    // ---------------- Catálogo: exercícios e aparelhos ----------------
//
//    suspend fun exercicios(): List<Exercicio> =
//        db.collection(Colecoes.EXERCICIOS).get().aguardar().toObjects(Exercicio::class.java).sortedBy { it.nome }
//
//    suspend fun salvarExercicioCatalogo(e: Exercicio): Exercicio {
//        val col = db.collection(Colecoes.EXERCICIOS)
//        val ref = if (e.id.isBlank()) col.document() else col.document(e.id)
//        ref.set(e).aguardar()
//        return e.copy(id = ref.id)
//    }
//
//    suspend fun aparelhos(): List<Aparelho> =
//        db.collection(Colecoes.APARELHOS).get().aguardar().toObjects(Aparelho::class.java).sortedBy { it.nome }
//
//    suspend fun salvarAparelho(a: Aparelho): Aparelho {
//        val col = db.collection(Colecoes.APARELHOS)
//        val ref = if (a.id.isBlank()) col.document() else col.document(a.id)
//        ref.set(a).aguardar()
//        return a.copy(id = ref.id)
//    }
//
//    // ---------------- Avisos ----------------
//
//    /** Mais recentes primeiro. */
//    suspend fun avisos(): List<Aviso> =
//        db.collection(Colecoes.AVISOS).orderBy("criadoEm", Query.Direction.DESCENDING)
//            .get().aguardar().toObjects(Aviso::class.java)
//
//    /** Só admin (decisão 12). */
//    suspend fun enviarAviso(titulo: String, mensagem: String): String {
//        val ref = db.collection(Colecoes.AVISOS).document()
//        ref.set(Aviso(titulo = titulo, mensagem = mensagem, autorId = uidObrigatorio())).aguardar()
//        return ref.id
//    }
//
//    suspend fun removerAviso(id: String) {
//        db.collection(Colecoes.AVISOS).document(id).delete().aguardar()
//    }
//
//    // ---------------- Compromissos (agenda do instrutor) ----------------
//
//    suspend fun compromissosDoInstrutor(instrutorId: String): List<Compromisso> =
//        db.collection(Colecoes.COMPROMISSOS).whereEqualTo("instrutorId", instrutorId)
//            .get().aguardar().toObjects(Compromisso::class.java).sortedBy { it.data }
//
//    suspend fun salvarCompromisso(c: Compromisso): Compromisso {
//        val col = db.collection(Colecoes.COMPROMISSOS)
//        val ref = if (c.id.isBlank()) col.document() else col.document(c.id)
//        ref.set(c).aguardar()
//        return c.copy(id = ref.id)
//    }
//}
//
//// =====================================================================================
////  3. TESTE AUTOMÁTICO
////
////  Antes de rodar:
////   a) Firebase console > Authentication > Sign-in method > E-mail/senha: ATIVAR.
////   b) Firebase console > Firestore > Regras: colar o firestore.rules e PUBLICAR.
////   c) (Para a Parte 2) criar o primeiro admin à mão:
////        - Authentication > Adicionar usuário: e-mail "admin@unigym.app", senha à sua escolha.
////        - Copiar o "UID do usuário".
////        - Firestore > Iniciar coleção "usuarios" > ID do documento = esse UID, com os campos:
////            nome: "Admin"  (string)
////            papel: "ADMIN" (string)
////            ativo: true    (boolean)
////
////  Parte 1 (sempre roda): contas de aluno, perfil, avaliações e o que o aluno NÃO pode fazer.
////  Parte 2 (só com adminLogin/adminSenha): admin cria instrutor, vincula, cria modalidade;
////          instrutor monta "Dia 1 — Perna"; aluno vê o treino e marca exercício concluído.
////
////  Cada linha do log começa com OK ou FALHOU. Itens "(bloqueado)" são testes em que a
////  regra de segurança TINHA que negar o acesso — se aparecerem como FALHOU, a regra está aberta.
////  Pode rodar várias vezes: as contas de teste são reaproveitadas.
////  Contas criadas: 9990001 e 9990002 (alunos), 9990003 (instrutor), senha Unigym2026x.
//// =====================================================================================
//
//object UniGymTeste {
//
//    private const val SENHA = "Unigym2026x"
//    private const val MAT_ALUNO1 = "9990001"
//    private const val MAT_ALUNO2 = "9990002"
//    private const val MAT_INSTRUTOR = "9990003"
//
//    private class Relatorio(private val log: (String) -> Unit) {
//        var ok = 0
//        var falhas = 0
//
//        fun titulo(t: String) = log("===== $t =====")
//        fun info(t: String) = log("        $t")
//
//        suspend fun <T> etapa(nome: String, bloco: suspend () -> T): T? =
//            try {
//                val v = bloco()
//                ok++
//                log("OK      $nome")
//                v
//            } catch (e: CancellationException) {
//                throw e
//            } catch (e: Exception) {
//                falhas++
//                val codigo = (e as? FirebaseFirestoreException)?.code?.name ?: e.javaClass.simpleName
//                log("FALHOU  $nome -> $codigo: ${e.message}")
//                null
//            }
//
//        /** Passa só se o Firestore NEGAR (PERMISSION_DENIED). */
//        suspend fun negado(nome: String, bloco: suspend () -> Any?) {
//            try {
//                bloco()
//                falhas++
//                log("FALHOU  $nome -> deveria ser bloqueado, mas passou")
//            } catch (e: CancellationException) {
//                throw e
//            } catch (e: FirebaseFirestoreException) {
//                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
//                    ok++
//                    log("OK      $nome (bloqueado)")
//                } else {
//                    falhas++
//                    log("FALHOU  $nome -> erro inesperado ${e.code}: ${e.message}")
//                }
//            } catch (e: Exception) {
//                falhas++
//                log("FALHOU  $nome -> erro inesperado ${e.javaClass.simpleName}: ${e.message}")
//            }
//        }
//
//        fun fim(): String {
//            val s = "Resultado: $ok OK, $falhas falha(s)"
//            log("===== $s =====")
//            return s
//        }
//    }
//
//    suspend fun rodar(
//        context: Context,
//        adminLogin: String? = null,
//        adminSenha: String? = null,
//        log: (String) -> Unit
//    ): String {
//        val r = Relatorio(log)
//        val repo = UniGymRepo()
//        repo.sair()
//
//        // ---------------------------------------------------------------- Parte 1
//        r.titulo("Parte 1 — aluno")
//        val aluno2 = r.etapa("Criar/entrar aluno de teste 2 ($MAT_ALUNO2)") {
//            repo.entrarOuCadastrarAluno(MAT_ALUNO2, SENHA, "Aluno Teste 2")
//        }
//        repo.sair()
//        val aluno1 = r.etapa("Criar/entrar aluno de teste 1 ($MAT_ALUNO1)") {
//            repo.entrarOuCadastrarAluno(MAT_ALUNO1, SENHA, "Aluno Teste 1")
//        }
//        if (aluno1 == null || aluno2 == null) {
//            r.info("Sem as contas de teste não dá para seguir. Confira se E-mail/senha está ativo no Authentication.")
//            return r.fim()
//        }
//
//        r.etapa("Aluno lê o próprio perfil") { repo.meuUsuario() ?: error("perfil não encontrado") }
//        r.negado("Aluno lê o perfil de outro aluno") { repo.usuario(aluno2.id) }
//        r.negado("Aluno se promove a ADMIN") {
//            repo.db.collection(Colecoes.USUARIOS).document(aluno1.id).update("papel", "ADMIN").aguardar()
//        }
//        r.negado("Aluno muda o próprio status (ativo)") {
//            repo.db.collection(Colecoes.USUARIOS).document(aluno1.id).update("ativo", false).aguardar()
//        }
//        r.etapa("Aluno atualiza o próprio telefone") { repo.atualizarMeuPerfil(telefone = "(85) 90000-0001") }
//        r.etapa("Aluno registra avaliação física") {
//            repo.adicionarAvaliacao(
//                aluno1.id,
//                AvaliacaoFisica(altura = 1.70, peso = 65.0, medidaBraco = 30.0, medidaPeito = 90.0, medidaCintura = 75.0)
//            )
//        }
//        r.etapa("Aluno lista as próprias avaliações") {
//            val lista = repo.avaliacoes(aluno1.id)
//            r.info("${lista.size} avaliação(ões); IMC da última: ${lista.firstOrNull()?.imc()}")
//        }
//        r.negado("Aluno lê avaliações de outro aluno") { repo.avaliacoes(aluno2.id) }
//        r.etapa("Aluno lista modalidades, aparelhos, professores e avisos") {
//            r.info("${repo.modalidades().size} modalidade(s), ${repo.aparelhos().size} aparelho(s), " +
//                    "${repo.professores().size} professor(es), ${repo.avisos().size} aviso(s)")
//        }
//        r.negado("Aluno cria modalidade") { repo.salvarModalidade(Modalidade(nome = "Teste indevido")) }
//        r.negado("Aluno envia aviso") { repo.enviarAviso("Indevido", "Aluno não pode publicar") }
//        r.negado("Aluno cria treino para si mesmo") {
//            repo.criarTreino(Treino(alunoId = aluno1.id, instrutorId = aluno1.id, nome = "Indevido"))
//        }
//        r.negado("Aluno lista TODOS os treinos (sem filtro)") {
//            repo.db.collection(Colecoes.TREINOS).get().aguardar()
//        }
//        r.negado("Aluno lista TODOS os usuários") { repo.todosUsuarios() }
//        r.negado("Aluno cria vínculo com instrutor") { repo.vincular(aluno1.id, aluno1.id) }
//        repo.sair()
//
//        if (adminLogin.isNullOrBlank() || adminSenha.isNullOrBlank()) {
//            r.info("Parte 2 pulada: passe adminLogin e adminSenha para testar admin e instrutor.")
//            return r.fim()
//        }
//
//        // ---------------------------------------------------------------- Parte 2
//        r.titulo("Parte 2 — admin")
//        val admin = r.etapa("Admin entra") { repo.entrar(adminLogin, adminSenha) }
//        if (admin == null || admin.papel != Papel.ADMIN) {
//            r.info("Conta de admin não encontrada ou sem papel ADMIN no documento usuarios/{uid}.")
//            repo.sair()
//            return r.fim()
//        }
//        r.etapa("Admin lista todos os usuários") { r.info("${repo.todosUsuarios().size} usuário(s)") }
//        val instrutor = r.etapa("Admin cria conta de instrutor ($MAT_INSTRUTOR)") {
//            repo.criarContaPeloAdmin(context, MAT_INSTRUTOR, SENHA, "Instrutor Teste", Papel.INSTRUTOR,
//                telefone = "(85) 90000-0003", especialidade = "Musculação")
//        }
//        if (instrutor == null) { repo.sair(); return r.fim() }
//        r.etapa("Admin vincula instrutor ao aluno 1") { repo.vincular(instrutor.id, aluno1.id) }
//        val modalidade = r.etapa("Admin cria modalidade") {
//            repo.salvarModalidade(
//                Modalidade(
//                    nome = "Musculação (teste)", valorMensal = 0.0, ordem = 99,
//                    horarios = listOf(
//                        HorarioModalidade("Segunda", "06:00", "22:00"),
//                        HorarioModalidade("Quarta", "06:00", "22:00")
//                    )
//                )
//            )
//        }
//        r.etapa("Admin cadastra aparelho e exercício no catálogo") {
//            val leg = repo.salvarAparelho(Aparelho(nome = "Leg Press (teste)", tipo = "Força"))
//            repo.salvarExercicioCatalogo(Exercicio(nome = "Leg Press (teste)", tipo = "Perna", equipamentoIds = listOf(leg.id)))
//        }
//        r.etapa("Admin envia aviso") { repo.enviarAviso("Aviso de teste", "Gerado pelo UniGymTeste") }
//        repo.sair()
//
//        r.titulo("Parte 2 — instrutor")
//        r.etapa("Instrutor entra") { repo.entrar(MAT_INSTRUTOR, SENHA) }
//        r.etapa("Instrutor vê os alunos vinculados") {
//            r.info("Alunos: " + repo.alunosDoInstrutor(instrutor.id).joinToString { it.nome })
//        }
//        r.etapa("Instrutor lê o perfil do aluno vinculado") { repo.usuario(aluno1.id) ?: error("não encontrado") }
//        r.negado("Instrutor lê aluno NÃO vinculado") { repo.usuario(aluno2.id) }
//        r.etapa("Instrutor define a própria escala") {
//            repo.salvarEscala(Escala(instrutorId = instrutor.id, dia = "Segunda", horaInicio = "08:00", horaTermino = "12:00"))
//        }
//        val treino = r.etapa("Instrutor cria \"Dia 1 — Perna\" para o aluno 1") {
//            repo.criarTreino(Treino(alunoId = aluno1.id, instrutorId = instrutor.id, nome = "Dia 1 — Perna", ordem = 1))
//        }
//        if (treino != null) {
//            r.etapa("Instrutor adiciona a sequência de exercícios") {
//                repo.salvarExercicio(treino.id, TreinoExercicio(nome = "Agachamento livre", series = 4, repeticoes = 10, carga = 40.0, descanso = 90, ordem = 1))
//                repo.salvarExercicio(treino.id, TreinoExercicio(nome = "Leg press", series = 4, repeticoes = 12, carga = 120.0, descanso = 90, ordem = 2))
//                repo.salvarExercicio(treino.id, TreinoExercicio(nome = "Cadeira extensora", series = 3, repeticoes = 15, carga = 35.0, descanso = 60, ordem = 3))
//            }
//        }
//        r.negado("Instrutor cria treino para aluno NÃO vinculado") {
//            repo.criarTreino(Treino(alunoId = aluno2.id, instrutorId = instrutor.id, nome = "Indevido"))
//        }
//        r.negado("Instrutor envia aviso") { repo.enviarAviso("Indevido", "Só o admin publica") }
//        repo.sair()
//
//        r.titulo("Parte 2 — aluno vê o treino")
//        r.etapa("Aluno 1 entra") { repo.entrar(MAT_ALUNO1, SENHA) }
//        val treinos = r.etapa("Aluno vê os próprios treinos") {
//            repo.treinosDoAluno(aluno1.id).also { lista -> r.info("Treinos: " + lista.joinToString { it.nome }) }
//        }
//        val dia = treinos?.firstOrNull()
//        if (dia != null) {
//            val exercicios = r.etapa("Aluno vê a sequência de \"${dia.nome}\"") {
//                repo.exerciciosDoTreino(dia.id).also { lista ->
//                    lista.forEach { r.info("${it.ordem}. ${it.nome} — ${it.series}x${it.repeticoes}, ${it.carga} kg") }
//                }
//            }
//            val primeiro = exercicios?.firstOrNull()
//            if (primeiro != null) {
//                r.etapa("Aluno marca exercício como concluído") { repo.marcarConcluido(dia.id, primeiro.id, true) }
//                r.negado("Aluno altera a carga do exercício") {
//                    repo.salvarExercicio(dia.id, primeiro.copy(carga = 999.0))
//                }
//            }
//        }
//        if (modalidade != null) {
//            r.etapa("Aluno se matricula na modalidade") { repo.matricular(aluno1.id, modalidade.id) }
//            r.etapa("Aluno vê as próprias matrículas") { r.info("${repo.matriculasDo(aluno1.id).size} matrícula(s)") }
//        }
//        repo.sair()
//
//        return r.fim()
//    }
//}
