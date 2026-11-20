package com.unigym.app.data

/*
 * UniGym — camada de banco (Firebase Auth + Cloud Firestore).
 *
 * O que tem no pacote:
 *   1. Modelos (data classes) de cada coleção, um arquivo por classe, seguindo o modelo ER revisado (sem pagamento).
 *   2. UniGymRepo (este arquivo): todas as leituras e gravações, com funções "suspend".
 *   3. UniGymTeste (UniGymTeste.kt): roda um roteiro que testa o banco E as regras de segurança.
 *
 * Dependências (no app/build.gradle.kts):
 *   implementation(platform("com.google.firebase:firebase-bom:33.16.0"))
 *   implementation("com.google.firebase:firebase-auth")
 *   implementation("com.google.firebase:firebase-firestore")
 *   implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")   // lifecycleScope + coroutines
 *
 * Como testar (resumo; detalhes em UniGymTeste.kt):
 *   - Publique o firestore.rules no console (Firestore > Regras).
 *   - Numa Activity:
 *       lifecycleScope.launch {
 *           UniGymTeste.rodar(this@MainActivity, adminLogin = "admin", adminSenha = "SuaSenha1") {
 *               Log.d("UNIGYM", it)
 *           }
 *       }
 *   - Veja o resultado no Logcat filtrando por "UNIGYM".
 */

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// =====================================================================================
//  2. REPOSITÓRIO
// =====================================================================================

/** Espera uma Task do Firebase dentro de uma coroutine (sem dependência extra). */
suspend fun <T> Task<T>.aguardar(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { t ->
        if (t.isSuccessful) cont.resume(t.result)
        else cont.resumeWithException(t.exception ?: RuntimeException("Falha no Firebase"))
    }
}

class UniGymRepo(
    val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    companion object {
        /** Login por matrícula vira e-mail interno: "2526133" -> "2526133@unigym.app". */
        const val DOMINIO = "@unigym.app"

        fun emailDe(login: String): String {
            val l = login.trim().lowercase()
            return if (l.contains('@')) l else l + DOMINIO
        }
    }

    private fun usuarios() = db.collection(Colecoes.USUARIOS)

    val uidAtual: String? get() = auth.currentUser?.uid

    private fun uidObrigatorio(): String =
        uidAtual ?: throw IllegalStateException("Nenhum usuário logado")

    // ---------------- Login e cadastro ----------------

    /** Entra com matrícula (ou e-mail) e senha. Devolve o usuário do banco. */
    suspend fun entrar(login: String, senha: String): Usuario {
        auth.signInWithEmailAndPassword(emailDe(login), senha).aguardar()
        val u = meuUsuario()
        if (u == null) { auth.signOut(); throw IllegalStateException("Usuário sem cadastro no banco") }
        if (!u.ativo) { auth.signOut(); throw IllegalStateException("Usuário desativado") }
        return u
    }

    fun sair() = auth.signOut()

    /**
     * Cadastro feito pelo próprio aluno (tela de cadastro).
     * As regras só deixam criar a PRÓPRIA conta e sempre como ALUNO.
     */
    suspend fun cadastrarAluno(matricula: String, senha: String, nome: String, email: String = ""): Usuario {
        val r = auth.createUserWithEmailAndPassword(emailDe(matricula), senha).aguardar()
        val uid = r.user?.uid ?: throw IllegalStateException("Conta criada sem uid")
        val u = Usuario(
            nome = nome,
            email = email.ifBlank { emailDe(matricula) },
            matricula = matricula.trim(),
            papel = Papel.ALUNO
        )
        usuarios().document(uid).set(u).aguardar()
        return u.copy(id = uid)
    }

    /** Entra; se a conta ainda não existe, cadastra como aluno. Útil para dados de teste. */
    suspend fun entrarOuCadastrarAluno(matricula: String, senha: String, nome: String): Usuario =
        try {
            cadastrarAluno(matricula, senha, nome)
        } catch (e: FirebaseAuthUserCollisionException) {
            auth.signInWithEmailAndPassword(emailDe(matricula), senha).aguardar()
            meuUsuario() ?: run {
                val u = Usuario(nome = nome, email = emailDe(matricula), matricula = matricula, papel = Papel.ALUNO)
                usuarios().document(uidObrigatorio()).set(u).aguardar()
                u.copy(id = uidObrigatorio())
            }
        }

    /**
     * O admin cria a conta de OUTRA pessoa (ex.: instrutor) sem ser deslogado.
     * Usa uma segunda instância do Firebase só para o cadastro no Auth.
     * Se a conta já existir no Auth, só atualiza o documento.
     */
    suspend fun criarContaPeloAdmin(
        context: Context, login: String, senha: String, nome: String, papel: Papel,
        telefone: String = "", especialidade: String = ""
    ): Usuario {
        val principal = FirebaseApp.getInstance()
        val secundario = FirebaseApp.getApps(context).firstOrNull { it.name == "cadastro" }
            ?: FirebaseApp.initializeApp(context, principal.options, "cadastro")
        val auth2 = FirebaseAuth.getInstance(secundario)
        val email = emailDe(login)
        val uidOuNulo: String? = try {
            auth2.createUserWithEmailAndPassword(email, senha).aguardar().user?.uid
        } catch (e: FirebaseAuthUserCollisionException) {
            auth2.signInWithEmailAndPassword(email, senha).aguardar().user?.uid
        }
        val uid = uidOuNulo ?: throw IllegalStateException("Não foi possível obter o uid da nova conta")
        auth2.signOut()

        val u = Usuario(nome = nome, email = email, matricula = login.trim(), papel = papel, telefone = telefone)
        usuarios().document(uid).set(u).aguardar()   // regra: só admin cria conta de outra pessoa
        if (papel == Papel.INSTRUTOR) {
            db.collection(Colecoes.PROFESSORES).document(uid)
                .set(Professor(nome = nome, telefone = telefone, email = email, especialidade = especialidade))
                .aguardar()
        }
        return u.copy(id = uid)
    }

    // ---------------- Usuários ----------------

    suspend fun meuUsuario(): Usuario? = usuario(uidObrigatorio())

    suspend fun usuario(uid: String): Usuario? =
        usuarios().document(uid).get().aguardar().toObject(Usuario::class.java)

    /** O usuário só muda nome e telefone; papel, ativo e matrícula só o admin muda. */
    suspend fun atualizarMeuPerfil(nome: String? = null, telefone: String? = null) {
        val campos = mutableMapOf<String, Any>()
        if (nome != null) campos["nome"] = nome
        if (telefone != null) campos["telefone"] = telefone
        if (campos.isNotEmpty()) usuarios().document(uidObrigatorio()).update(campos).aguardar()
    }

    /** Só admin. */
    suspend fun todosUsuarios(): List<Usuario> =
        usuarios().get().aguardar().toObjects(Usuario::class.java).sortedBy { it.nome }

    /** Só admin. */
    suspend fun definirPapelEAtivo(uid: String, papel: Papel? = null, ativo: Boolean? = null) {
        val campos = mutableMapOf<String, Any>()
        if (papel != null) campos["papel"] = papel.name
        if (ativo != null) campos["ativo"] = ativo
        if (campos.isNotEmpty()) usuarios().document(uid).update(campos).aguardar()
    }

    suspend fun marcarAvisosLidos(ids: List<String>) {
        if (ids.isEmpty()) return
        usuarios().document(uidObrigatorio())
            .update("avisosLidos", com.google.firebase.firestore.FieldValue.arrayUnion(*ids.toTypedArray()))
            .aguardar()
    }

    // ---------------- Avaliação física ----------------

    suspend fun adicionarAvaliacao(alunoId: String, a: AvaliacaoFisica): String {
        val ref = usuarios().document(alunoId).collection(Colecoes.AVALIACOES).document()
        ref.set(a).aguardar()
        return ref.id
    }

    /** Mais recente primeiro. */
    suspend fun avaliacoes(alunoId: String): List<AvaliacaoFisica> =
        usuarios().document(alunoId).collection(Colecoes.AVALIACOES)
            .orderBy("data", Query.Direction.DESCENDING)
            .get().aguardar().toObjects(AvaliacaoFisica::class.java)

    // ---------------- Vínculo instrutor-aluno ----------------

    /** Só admin. */
    suspend fun vincular(instrutorId: String, alunoId: String) {
        db.collection(Colecoes.VINCULOS).document("${instrutorId}_$alunoId")
            .set(Vinculo(instrutorId = instrutorId, alunoId = alunoId)).aguardar()
    }

    /** Só admin. */
    suspend fun desvincular(instrutorId: String, alunoId: String) {
        db.collection(Colecoes.VINCULOS).document("${instrutorId}_$alunoId").delete().aguardar()
    }

    /** Alunos vinculados ao instrutor (tela Meus Alunos). */
    suspend fun alunosDoInstrutor(instrutorId: String): List<Usuario> {
        val vinculos = db.collection(Colecoes.VINCULOS)
            .whereEqualTo("instrutorId", instrutorId)
            .get().aguardar().toObjects(Vinculo::class.java)
        return vinculos.mapNotNull { usuario(it.alunoId) }.sortedBy { it.nome }
    }

    // ---------------- Professores e escala ----------------

    suspend fun professores(): List<Professor> =
        db.collection(Colecoes.PROFESSORES).get().aguardar().toObjects(Professor::class.java).sortedBy { it.nome }

    suspend fun escalaDo(instrutorId: String): List<Escala> =
        db.collection(Colecoes.ESCALA).whereEqualTo("instrutorId", instrutorId)
            .get().aguardar().toObjects(Escala::class.java)

    suspend fun salvarEscala(e: Escala) {
        db.collection(Colecoes.ESCALA).document("${e.instrutorId}_${e.dia}").set(e).aguardar()
    }

    // ---------------- Modalidades e matrículas ----------------

    suspend fun modalidades(): List<Modalidade> =
        db.collection(Colecoes.MODALIDADES).orderBy("ordem")
            .get().aguardar().toObjects(Modalidade::class.java)

    /** Só admin. Cria (id vazio) ou atualiza. */
    suspend fun salvarModalidade(m: Modalidade): Modalidade {
        val col = db.collection(Colecoes.MODALIDADES)
        val ref = if (m.id.isBlank()) col.document() else col.document(m.id)
        ref.set(m).aguardar()
        return m.copy(id = ref.id)
    }

    /** Decisão 10: o aluno pode estar em várias modalidades ao mesmo tempo. */
    suspend fun matricular(alunoId: String, modalidadeId: String) {
        db.collection(Colecoes.MATRICULAS).document("${alunoId}_$modalidadeId")
            .set(Matricula(alunoId = alunoId, modalidadeId = modalidadeId)).aguardar()
    }

    suspend fun matriculasDo(alunoId: String): List<Matricula> =
        db.collection(Colecoes.MATRICULAS).whereEqualTo("alunoId", alunoId)
            .get().aguardar().toObjects(Matricula::class.java)

    // ---------------- Treinos ----------------

    /** Treinos do aluno (Dia 1, Dia 2...). Ordenado no app para não exigir índice composto. */
    suspend fun treinosDoAluno(alunoId: String): List<Treino> =
        db.collection(Colecoes.TREINOS).whereEqualTo("alunoId", alunoId)
            .get().aguardar().toObjects(Treino::class.java).sortedBy { it.ordem }

    suspend fun treinosDoInstrutor(instrutorId: String): List<Treino> =
        db.collection(Colecoes.TREINOS).whereEqualTo("instrutorId", instrutorId)
            .get().aguardar().toObjects(Treino::class.java).sortedBy { it.ordem }

    /** Só o instrutor vinculado ao aluno (decisão 11). Cria (id vazio) ou atualiza. */
    suspend fun criarTreino(t: Treino): Treino {
        val col = db.collection(Colecoes.TREINOS)
        val ref = if (t.id.isBlank()) col.document() else col.document(t.id)
        ref.set(t).aguardar()
        return t.copy(id = ref.id)
    }

    suspend fun excluirTreino(treinoId: String) {
        db.collection(Colecoes.TREINOS).document(treinoId).delete().aguardar()
    }

    suspend fun exerciciosDoTreino(treinoId: String): List<TreinoExercicio> =
        db.collection(Colecoes.TREINOS).document(treinoId).collection(Colecoes.EXERCICIOS_TREINO)
            .orderBy("ordem").get().aguardar().toObjects(TreinoExercicio::class.java)

    /** Só o instrutor do treino. Cria (id vazio) ou atualiza. */
    suspend fun salvarExercicio(treinoId: String, e: TreinoExercicio): TreinoExercicio {
        val col = db.collection(Colecoes.TREINOS).document(treinoId).collection(Colecoes.EXERCICIOS_TREINO)
        val ref = if (e.id.isBlank()) col.document() else col.document(e.id)
        ref.set(e).aguardar()
        return e.copy(id = ref.id)
    }

    /** O aluno só pode mudar o campo "concluido". */
    suspend fun marcarConcluido(treinoId: String, exercicioId: String, concluido: Boolean) {
        db.collection(Colecoes.TREINOS).document(treinoId)
            .collection(Colecoes.EXERCICIOS_TREINO).document(exercicioId)
            .update("concluido", concluido).aguardar()
    }

    // ---------------- Catálogo: exercícios e aparelhos ----------------

    suspend fun exercicios(): List<Exercicio> =
        db.collection(Colecoes.EXERCICIOS).get().aguardar().toObjects(Exercicio::class.java).sortedBy { it.nome }

    suspend fun salvarExercicioCatalogo(e: Exercicio): Exercicio {
        val col = db.collection(Colecoes.EXERCICIOS)
        val ref = if (e.id.isBlank()) col.document() else col.document(e.id)
        ref.set(e).aguardar()
        return e.copy(id = ref.id)
    }

    suspend fun aparelhos(): List<Aparelho> =
        db.collection(Colecoes.APARELHOS).get().aguardar().toObjects(Aparelho::class.java).sortedBy { it.nome }

    suspend fun salvarAparelho(a: Aparelho): Aparelho {
        val col = db.collection(Colecoes.APARELHOS)
        val ref = if (a.id.isBlank()) col.document() else col.document(a.id)
        ref.set(a).aguardar()
        return a.copy(id = ref.id)
    }

    // ---------------- Avisos ----------------

    /** Mais recentes primeiro. */
    suspend fun avisos(): List<Aviso> =
        db.collection(Colecoes.AVISOS).orderBy("criadoEm", Query.Direction.DESCENDING)
            .get().aguardar().toObjects(Aviso::class.java)

    /** Só admin (decisão 12). */
    suspend fun enviarAviso(titulo: String, mensagem: String): String {
        val ref = db.collection(Colecoes.AVISOS).document()
        ref.set(Aviso(titulo = titulo, mensagem = mensagem, autorId = uidObrigatorio())).aguardar()
        return ref.id
    }

    suspend fun removerAviso(id: String) {
        db.collection(Colecoes.AVISOS).document(id).delete().aguardar()
    }

    // ---------------- Compromissos (agenda do instrutor) ----------------

    suspend fun compromissosDoInstrutor(instrutorId: String): List<Compromisso> =
        db.collection(Colecoes.COMPROMISSOS).whereEqualTo("instrutorId", instrutorId)
            .get().aguardar().toObjects(Compromisso::class.java).sortedBy { it.data }

    suspend fun salvarCompromisso(c: Compromisso): Compromisso {
        val col = db.collection(Colecoes.COMPROMISSOS)
        val ref = if (c.id.isBlank()) col.document() else col.document(c.id)
        ref.set(c).aguardar()
        return c.copy(id = ref.id)
    }
}
