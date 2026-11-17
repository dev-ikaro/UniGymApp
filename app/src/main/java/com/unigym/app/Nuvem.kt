package com.unigym.app

import android.graphics.Color
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions

/**
 * Ligacao do app com o FIREBASE:
 *  - Firebase Authentication  -> login/cadastro (e-mail + senha)
 *  - Cloud Firestore          -> banco de dados (colecoes abaixo)
 *
 * Colecoes do Firestore:
 *   usuarios ................ 1 documento por usuario (id = matricula ou e-mail, minusculo)
 *   modalidades ............. natacao, pilates...
 *   professores ............. cartoes dos professores (tela Professores)
 *   aparelhos ............... maquinas da academia
 *   avisos .................. central de avisos (admin envia, aluno le)
 *   pagamentos .............. pagamentos/transacoes de cada aluno (campo "aluno")
 *   treino .................. 1 documento por aluno (id = matricula): treinos do dia, dias e ficha A/B/C
 *   treinos_padrao .......... treinos padrao (admin)
 *   horarios_funcionamento .. horarios da academia (admin)
 *   compromissos ............ agenda do professor
 *   escala .................. escala de trabalho do professor
 *
 * As telas NAO falam com o Firebase direto: elas leem as listas dos "Repo" (Dados.kt).
 * Aqui o app baixa o Firestore para essas listas (carregarTudo) e grava as mudancas.
 *
 * A senha fica SO no Firebase Authentication, nunca no Firestore.
 */
object Nuvem {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    private const val DOMINIO = "@unigym.app"

    /** Matricula/usuario vira e-mail para o Firebase Auth ("2526133" -> "2526133@unigym.app"). */
    fun emailDe(login: String): String {
        val l = login.trim().lowercase()
        return if (l.contains('@')) l else l + DOMINIO
    }

    private fun loginDe(email: String): String =
        if (email.endsWith(DOMINIO)) email.removeSuffix(DOMINIO) else email

    private fun idDe(login: String) = login.trim().lowercase()

    fun logado(): Boolean = auth.currentUser != null

    fun sair() {
        auth.signOut()
        Sessao.usuario = null
    }

    fun msgErro(e: Exception?): String = when {
        e is FirebaseNetworkException -> "Sem conexão com a internet"
        e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Sem permissão no Firestore. Confira as regras do banco."
        else -> e?.localizedMessage ?: "Erro ao falar com o Firebase"
    }

    // =====================================================================================
    //  LOGIN / CADASTRO
    // =====================================================================================

    /** Entra com matricula (ou e-mail) e senha. Em caso de sucesso ja baixa todos os dados. */
    fun entrar(login: String, senha: String, ok: () -> Unit, falha: (String) -> Unit) {
        if (login.isBlank() || senha.isEmpty()) { falha("Informe matrícula e senha"); return }
        auth.signInWithEmailAndPassword(emailDe(login), senha)
            .addOnSuccessListener { abrirSessao(login, ok, falha) }
            .addOnFailureListener { e ->
                falha(if (e is FirebaseNetworkException) "Sem conexão com a internet" else "Matrícula ou senha incorretas")
            }
    }

    /** Se o Firebase ja lembra do usuario (login anterior), entra direto sem pedir a senha. */
    fun retomarSessao(ok: () -> Unit, falha: (String) -> Unit) {
        val email = auth.currentUser?.email
        if (email == null) { falha(""); return }
        abrirSessao(loginDe(email), ok, falha)
    }

    private fun abrirSessao(login: String, ok: () -> Unit, falha: (String) -> Unit) {
        db.collection("usuarios").document(idDe(login)).get()
            .addOnSuccessListener { d ->
                val u = if (d.exists()) usuarioDe(d) else null
                when {
                    u == null -> { auth.signOut(); falha("Usuário sem cadastro no banco de dados") }
                    !u.ativo -> { auth.signOut(); falha("Usuário desativado") }
                    else -> {
                        Sessao.usuario = u
                        DadosRepo.altura = u.altura; DadosRepo.peso = u.peso
                        DadosRepo.braco = u.braco; DadosRepo.peito = u.peito; DadosRepo.cintura = u.cintura
                        carregarTudo(ok) { msg -> auth.signOut(); Sessao.usuario = null; falha(msg) }
                    }
                }
            }
            .addOnFailureListener { e -> auth.signOut(); falha(msgErro(e)) }
    }

    /** Cria a conta no Authentication e o documento em "usuarios". Falha "JA_CADASTRADO" se ja existe. */
    fun cadastrar(u: Usuario, ok: () -> Unit, falha: (String) -> Unit) {
        auth.createUserWithEmailAndPassword(emailDe(u.matricula), u.senha)
            .addOnSuccessListener {
                db.collection("usuarios").document(u.id).set(paraMapa(u))
                    .addOnCompleteListener { t ->
                        auth.signOut()
                        if (t.isSuccessful) ok() else falha(msgErro(t.exception))
                    }
            }
            .addOnFailureListener { e ->
                falha(if (e is FirebaseAuthUserCollisionException) "JA_CADASTRADO" else msgErro(e))
            }
    }

    /** Envia e-mail de redefinicao de senha (so chega se o cadastro foi feito com e-mail real). */
    fun recuperarSenha(login: String, depois: (Boolean) -> Unit) {
        auth.sendPasswordResetEmail(emailDe(login)).addOnCompleteListener { depois(it.isSuccessful) }
    }

    // =====================================================================================
    //  LEITURA (Firestore -> listas do app)
    // =====================================================================================

    fun carregarTudo(pronto: () -> Unit, falha: (String) -> Unit) {
        val eu = Sessao.usuario
        if (eu == null) { falha("Sem usuário logado"); return }
        val total = 11
        var feitas = 0
        var parou = false

        fun fim() { feitas++; if (feitas == total && !parou) pronto() }
        fun ruim(e: Exception) { if (!parou) { parou = true; falha(msgErro(e)) } }
        fun ler(colecao: String, tratar: (List<DocumentSnapshot>) -> Unit) {
            db.collection(colecao).get()
                .addOnSuccessListener { snap -> tratar(snap.documents); fim() }
                .addOnFailureListener { e -> ruim(e) }
        }

        ler("usuarios") { docs ->
            val lista = docs.mapNotNull { usuarioDe(it) }.sortedBy { it.nome }
            UsuarioRepo.usuarios.clear(); UsuarioRepo.usuarios.addAll(lista)
            ProfRepo.alunos.clear()
            ProfRepo.alunos.addAll(lista.filter { it.papel == Papel.ALUNO && !it.avulso }.map { alunoProfDe(it) })
        }
        ler("modalidades") { docs ->
            AcademiaRepo.modalidades.clear()
            AcademiaRepo.modalidades.addAll(docs.sortedBy { ordemDe(it) }.map {
                Modalidade(it.getString("nome").orEmpty(), it.getString("valor").orEmpty(), horariosDe(it.get("horarios")))
            })
        }
        ler("professores") { docs ->
            AcademiaRepo.professores.clear()
            AcademiaRepo.professores.addAll(docs.sortedBy { ordemDe(it) }.map {
                Professor(it.getString("nome").orEmpty(), it.getString("telefone").orEmpty(),
                    it.getString("email").orEmpty(), horariosDe(it.get("horarios")))
            })
        }
        ler("aparelhos") { docs ->
            AcademiaRepo.aparelhos.clear()
            AcademiaRepo.aparelhos.addAll(docs.sortedBy { ordemDe(it) }.map {
                Aparelho(it.getString("nome").orEmpty(), it.getString("tipo").orEmpty(),
                    it.getString("subtipo"), it.getBoolean("disponivel") ?: true)
            })
        }
        ler("avisos") { docs ->
            AvisoRepo.avisos.clear()
            AvisoRepo.avisos.addAll(docs.map {
                Aviso(it.getString("titulo").orEmpty(), it.getString("mensagem").orEmpty(),
                    it.id in eu.avisosLidos, it.id, it.getLong("criadoEm") ?: 0L)
            }.sortedByDescending { it.criadoEm })
        }
        ler("treinos_padrao") { docs ->
            AdminRepo.treinos.clear()
            AdminRepo.treinos.addAll(docs.sortedBy { ordemDe(it) }.map { itemDe(it) })
        }
        ler("horarios_funcionamento") { docs ->
            AdminRepo.horarios.clear()
            AdminRepo.horarios.addAll(docs.sortedBy { ordemDe(it) }.map { itemDe(it) })
        }

        // --- dados do aluno logado ---
        if (eu.papel == Papel.ALUNO) {
            db.collection("pagamentos").whereEqualTo("aluno", eu.id).get()
                .addOnSuccessListener { snap ->
                    val docs = snap.documents.sortedBy { ordemDe(it) }
                    AlunoRepo.pagamentos.clear()
                    AlunoRepo.transacoes.clear()
                    for (d in docs) {
                        if (d.getBoolean("proximo") == true) {
                            AlunoRepo.pagamentos.add(Pagamento(d.getString("data").orEmpty(),
                                d.getString("titulo").orEmpty(), (d.getLong("situacao") ?: 0L).toInt()))
                        } else {
                            AlunoRepo.transacoes.add(d.getString("titulo").orEmpty() to d.getString("valor").orEmpty())
                        }
                    }
                    fim()
                }
                .addOnFailureListener { e -> ruim(e) }
            db.collection("treino").document(eu.id).get()
                .addOnSuccessListener { d ->
                    AlunoRepo.treinosHoje.clear(); AlunoRepo.dias.clear()
                    if (d.exists()) {
                        for (m in listaDe(d.get("treinosHoje"))) {
                            AlunoRepo.treinosHoje.add(TreinoHoje(texto(m, "titulo"), texto(m, "partes"),
                                numero(m, "repeticoes").toInt(), numero(m, "series").toInt()))
                        }
                        for (m in listaDe(d.get("dias"))) {
                            val ex = (m["exercicios"] as? List<*>).orEmpty().map { it.toString() }
                            AlunoRepo.dias.add(DiaTreino(texto(m, "nome"), ex))
                        }
                        AlunoRepo.treinosRealizados = (d.getLong("realizados") ?: 0L).toInt()
                        AlunoRepo.treinosMeta = (d.getLong("meta") ?: 5L).toInt()
                    }
                    fim()
                }
                .addOnFailureListener { e -> ruim(e) }
        } else { fim(); fim() }

        // --- dados do professor logado ---
        if (eu.papel == Papel.PROFESSOR) {
            ler("compromissos") { docs ->
                ProfRepo.compromissos.clear(); ProfRepo.iniciadas.clear()
                ProfRepo.concluidas.clear(); ProfRepo.observacoes.clear()
                for (d in docs.filter { it.getString("professor") == eu.id }) {
                    ProfRepo.compromissos.add(Compromisso(d.id, (d.getLong("dia") ?: 0L).toInt(),
                        d.getString("horario").orEmpty(), d.getString("tipo").orEmpty(),
                        d.getString("aluno").orEmpty(), d.getString("local").orEmpty()))
                    when (d.getString("status")) {
                        "andamento" -> ProfRepo.iniciadas.add(d.id)
                        "concluida" -> ProfRepo.concluidas.add(d.id)
                    }
                    val obs = d.getString("obs").orEmpty()
                    if (obs.isNotEmpty()) ProfRepo.observacoes[d.id] = obs
                }
            }
            ler("escala") { docs ->
                ProfRepo.escala.clear()
                ProfRepo.escala.addAll(docs.filter { it.getString("professor") == eu.id }
                    .sortedBy { ordemDe(it) }
                    .map { EscalaDia(it.getString("dia").orEmpty(), it.getString("horario").orEmpty(), it.getBoolean("folga") ?: false) })
            }
        } else { fim(); fim() }
    }

    /** Baixa a ficha (Treino A/B/C) de um aluno. Se ainda nao existe, cria 3 treinos vazios. */
    fun carregarFicha(alunoId: String, pronto: (Boolean) -> Unit) {
        db.collection("treino").document(alunoId).get()
            .addOnSuccessListener { d ->
                ProfRepo.treinosAluno.clear()
                for (m in listaDe(d.get("ficha"))) {
                    val ex = (m["exercicios"] as? List<*>).orEmpty().mapNotNull { e ->
                        val x = (e as? Map<*, *>) ?: return@mapNotNull null
                        ExercicioProf(texto(x, "nome"), texto(x, "aparelho"), numero(x, "series").toInt(),
                            numero(x, "reps").toInt(), numero(x, "carga"), numero(x, "descanso").toInt())
                    }.toMutableList()
                    ProfRepo.treinosAluno.add(TreinoProf(texto(m, "letra"), texto(m, "titulo"), ex))
                }
                if (ProfRepo.treinosAluno.isEmpty()) {
                    for (l in listOf("A", "B", "C")) ProfRepo.treinosAluno.add(TreinoProf("Treino $l", "Novo treino", mutableListOf()))
                }
                pronto(true)
            }
            .addOnFailureListener { pronto(false) }
    }

    // =====================================================================================
    //  ESCRITA (app -> Firestore)
    // =====================================================================================

    fun salvarUsuario(u: Usuario, depois: (Boolean) -> Unit = {}) {
        db.collection("usuarios").document(u.id).set(paraMapa(u)).addOnCompleteListener { depois(it.isSuccessful) }
    }

    fun salvarMedidas(depois: (Boolean) -> Unit = {}) {
        val u = Sessao.usuario ?: return
        u.altura = DadosRepo.altura; u.peso = DadosRepo.peso
        u.braco = DadosRepo.braco; u.peito = DadosRepo.peito; u.cintura = DadosRepo.cintura
        salvarUsuario(u, depois)
    }

    /** Guarda quais avisos o usuario ja leu (para o numerinho vermelho do sino). */
    fun salvarLidos() {
        val u = Sessao.usuario ?: return
        u.avisosLidos.addAll(AvisoRepo.avisos.filter { it.lido }.map { it.id })
        db.collection("usuarios").document(u.id)
            .set(mapOf("avisosLidos" to u.avisosLidos.toList()), SetOptions.merge())
    }

    fun enviarAviso(titulo: String, mensagem: String, depois: (Boolean) -> Unit) {
        val agora = System.currentTimeMillis()
        val ref = db.collection("avisos").document()
        ref.set(mapOf("titulo" to titulo, "mensagem" to mensagem, "criadoEm" to agora))
            .addOnCompleteListener { t ->
                if (t.isSuccessful) AvisoRepo.avisos.add(0, Aviso(titulo, mensagem, false, ref.id, agora))
                depois(t.isSuccessful)
            }
    }

    fun removerAviso(a: Aviso, depois: (Boolean) -> Unit = {}) {
        if (a.id.isEmpty()) { depois(true); return }
        db.collection("avisos").document(a.id).delete().addOnCompleteListener { depois(it.isSuccessful) }
    }

    /** Cria ou atualiza um item de "treinos_padrao" ou "horarios_funcionamento". */
    fun salvarItem(colecao: String, item: ItemSimples, depois: (Boolean) -> Unit = {}) {
        val novo = item.id.isEmpty()
        val ref = if (novo) db.collection(colecao).document() else db.collection(colecao).document(item.id)
        if (novo) item.id = ref.id
        val dados = mutableMapOf<String, Any>("titulo" to item.titulo, "detalhe" to item.detalhe)
        if (novo) dados["ordem"] = System.currentTimeMillis()
        ref.set(dados, SetOptions.merge()).addOnCompleteListener { depois(it.isSuccessful) }
    }

    fun salvarAgendamento(id: String) {
        val status = when {
            id in ProfRepo.concluidas -> "concluida"
            id in ProfRepo.iniciadas -> "andamento"
            else -> ""
        }
        db.collection("compromissos").document(id)
            .set(mapOf("status" to status, "obs" to (ProfRepo.observacoes[id] ?: "")), SetOptions.merge())
    }

    fun salvarFicha(alunoId: String) {
        val ficha = ProfRepo.treinosAluno.map { t ->
            mapOf(
                "letra" to t.letra, "titulo" to t.titulo,
                "exercicios" to t.exercicios.map { e ->
                    mapOf("nome" to e.nome, "aparelho" to e.aparelho, "series" to e.series,
                        "reps" to e.reps, "carga" to e.carga, "descanso" to e.descanso)
                }
            )
        }
        db.collection("treino").document(alunoId).set(mapOf("ficha" to ficha), SetOptions.merge())
    }

    // =====================================================================================
    //  POPULAR O BANCO (so na 1a vez): contas de teste + dados de exemplo
    // =====================================================================================

    /**
     * Cria as contas de teste no Authentication e grava os dados de exemplo (Semente.kt) no Firestore.
     * Pode rodar mais de uma vez: contas que ja existem sao reaproveitadas e os documentos sao sobrescritos.
     */
    fun semear(progresso: (String) -> Unit, fim: (Boolean, String) -> Unit) {
        val lista = Semente.usuarios
        fun passo(i: Int) {
            if (i >= lista.size) { gravarSemente(progresso, fim); return }
            val u = lista[i]
            progresso("Conta ${i + 1}/${lista.size}: ${u.matricula}")
            fun gravarDoc() {
                db.collection("usuarios").document(u.id).set(paraMapa(u)).addOnCompleteListener { passo(i + 1) }
            }
            auth.createUserWithEmailAndPassword(emailDe(u.matricula), u.senha).addOnCompleteListener { t ->
                if (t.isSuccessful) gravarDoc()
                else auth.signInWithEmailAndPassword(emailDe(u.matricula), u.senha).addOnCompleteListener { gravarDoc() }
            }
        }
        passo(0)
    }

    private fun gravarSemente(progresso: (String) -> Unit, fim: (Boolean, String) -> Unit) {
        if (auth.currentUser == null) { fim(false, "Não foi possível entrar com as contas de teste"); return }
        progresso("Gravando dados de exemplo...")
        val b = db.batch()
        Semente.modalidades.forEachIndexed { i, m ->
            b.set(db.collection("modalidades").document("m${i + 1}"),
                mapOf("nome" to m.nome, "valor" to m.valor, "horarios" to horariosParaLista(m.horarios), "ordem" to i))
        }
        Semente.professores.forEachIndexed { i, p ->
            b.set(db.collection("professores").document("p${i + 1}"),
                mapOf("nome" to p.nome, "telefone" to p.telefone, "email" to p.email,
                    "horarios" to horariosParaLista(p.horarios), "ordem" to i))
        }
        Semente.aparelhos.forEachIndexed { i, a ->
            b.set(db.collection("aparelhos").document("a${i + 1}"),
                mapOf("nome" to a.nome, "tipo" to a.tipo, "subtipo" to a.subtipo, "disponivel" to a.disponivel, "ordem" to i))
        }
        val agora = System.currentTimeMillis()
        Semente.avisos.forEachIndexed { i, a ->
            b.set(db.collection("avisos").document("aviso${i + 1}"),
                mapOf("titulo" to a.titulo, "mensagem" to a.mensagem, "criadoEm" to agora - i * 1000L))
        }
        Semente.treinosPadrao.forEachIndexed { i, t ->
            b.set(db.collection("treinos_padrao").document("t${i + 1}"),
                mapOf("titulo" to t.titulo, "detalhe" to t.detalhe, "ordem" to i))
        }
        Semente.horariosFuncionamento.forEachIndexed { i, t ->
            b.set(db.collection("horarios_funcionamento").document("h${i + 1}"),
                mapOf("titulo" to t.titulo, "detalhe" to t.detalhe, "ordem" to i))
        }
        Semente.compromissos.forEach { c ->
            b.set(db.collection("compromissos").document(c.id),
                mapOf("professor" to "professor", "dia" to c.dia, "horario" to c.horario, "tipo" to c.tipo,
                    "aluno" to c.aluno, "local" to c.local, "status" to "", "obs" to ""))
        }
        Semente.escala.forEachIndexed { i, e ->
            b.set(db.collection("escala").document("professor_$i"),
                mapOf("professor" to "professor", "dia" to e.dia, "horario" to e.horario, "folga" to e.folga, "ordem" to i))
        }
        for (u in Semente.usuarios.filter { it.papel == Papel.ALUNO }) {
            // pagamentos
            Semente.pagamentosInicio.forEachIndexed { i, p ->
                b.set(db.collection("pagamentos").document("${u.id}_p$i"),
                    mapOf("aluno" to u.id, "proximo" to true, "data" to p.data, "titulo" to p.titulo,
                        "situacao" to p.situacao, "valor" to "R$ 80,00", "ordem" to i))
            }
            Semente.transacoes.forEachIndexed { i, (titulo, valor) ->
                b.set(db.collection("pagamentos").document("${u.id}_t$i"),
                    mapOf("aluno" to u.id, "proximo" to false, "titulo" to titulo, "valor" to valor, "ordem" to 10 + i))
            }
            // treino do aluno
            b.set(db.collection("treino").document(u.id), mapOf(
                "treinosHoje" to Semente.treinosHoje.map {
                    mapOf("titulo" to it.titulo, "partes" to it.partes, "repeticoes" to it.repeticoes, "series" to it.series)
                },
                "dias" to Semente.dias.map { mapOf("nome" to it.nome, "exercicios" to it.exercicios) },
                "realizados" to Semente.realizados, "meta" to Semente.meta,
                "ficha" to Semente.ficha().map { t ->
                    mapOf("letra" to t.letra, "titulo" to t.titulo, "exercicios" to t.exercicios.map { e ->
                        mapOf("nome" to e.nome, "aparelho" to e.aparelho, "series" to e.series,
                            "reps" to e.reps, "carga" to e.carga, "descanso" to e.descanso)
                    })
                }
            ))
        }
        b.commit().addOnCompleteListener { t ->
            auth.signOut()
            if (t.isSuccessful) fim(true, "Banco populado! Agora entre com uma conta de teste.")
            else fim(false, msgErro(t.exception))
        }
    }

    // =====================================================================================
    //  CONVERSOES  (objeto do app  <->  documento do Firestore)
    // =====================================================================================

    private fun paraMapa(u: Usuario): Map<String, Any> = mapOf(
        "nome" to u.nome, "email" to u.email, "matricula" to u.matricula, "papel" to u.papel.name,
        "telefone" to u.telefone, "cadastro" to u.cadastro, "ativo" to u.ativo, "detalhe" to u.detalhe,
        "avulso" to u.avulso, "idade" to u.idade, "peso" to u.peso, "altura" to u.altura,
        "braco" to u.braco, "peito" to u.peito, "cintura" to u.cintura,
        "avisosLidos" to u.avisosLidos.toList()
    )

    private fun usuarioDe(d: DocumentSnapshot): Usuario? {
        val nome = d.getString("nome") ?: return null
        val papel = try { Papel.valueOf(d.getString("papel") ?: "ALUNO") } catch (e: IllegalArgumentException) { Papel.ALUNO }
        val u = Usuario(
            nome = nome,
            email = d.getString("email").orEmpty(),
            matricula = d.getString("matricula") ?: d.id,
            papel = papel,
            senha = "",
            telefone = d.getString("telefone") ?: "",
            cadastro = d.getString("cadastro") ?: "",
            ativo = d.getBoolean("ativo") ?: true,
            detalhe = d.getString("detalhe") ?: "",
            avulso = d.getBoolean("avulso") ?: false,
            idade = (d.getLong("idade") ?: 24L).toInt(),
            peso = d.getDouble("peso") ?: 80.0,
            altura = d.getDouble("altura") ?: 1.90,
            braco = d.getDouble("braco") ?: 34.0,
            peito = d.getDouble("peito") ?: 98.0,
            cintura = d.getDouble("cintura") ?: 82.0
        )
        (d.get("avisosLidos") as? List<*>)?.forEach { if (it is String) u.avisosLidos.add(it) }
        return u
    }

    private val coresAvatar = listOf("#FEE2E2", "#E0F2FE", "#DCFCE7", "#F3E8FF", "#E0E7FF", "#FEF3C7")

    private fun alunoProfDe(u: Usuario) = AlunoProf(
        id = u.id, nome = u.nome, matricula = u.matricula, objetivo = u.detalhe,
        cor = Color.parseColor(coresAvatar[Math.abs(u.id.hashCode()) % coresAvatar.size]),
        idade = u.idade, peso = u.peso, altura = u.altura
    )

    private fun itemDe(d: DocumentSnapshot) =
        ItemSimples(d.getString("titulo").orEmpty(), d.getString("detalhe").orEmpty(), d.id)

    private fun ordemDe(d: DocumentSnapshot): Long = d.getLong("ordem") ?: 0L

    private fun horariosParaLista(h: List<Pair<String, String>>): List<Map<String, String>> =
        h.map { mapOf("dia" to it.first, "horario" to it.second) }

    private fun horariosDe(valor: Any?): List<Pair<String, String>> =
        (valor as? List<*>).orEmpty().mapNotNull { m ->
            val x = (m as? Map<*, *>) ?: return@mapNotNull null
            val dia = x["dia"] as? String
            val hor = x["horario"] as? String
            if (dia != null && hor != null) dia to hor else null
        }

    /** Lista de mapas (campo "array de map" do Firestore). */
    private fun listaDe(valor: Any?): List<Map<*, *>> =
        (valor as? List<*>).orEmpty().mapNotNull { it as? Map<*, *> }

    private fun texto(m: Map<*, *>, chave: String): String = (m[chave] as? String).orEmpty()
    private fun numero(m: Map<*, *>, chave: String): Double = (m[chave] as? Number)?.toDouble() ?: 0.0
}
