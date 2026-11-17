package com.unigym.app

import android.graphics.Color
import java.util.Locale

/*
 * Modelos e "repositorios" em memoria.
 *
 * Os dados de verdade ficam no FIREBASE (Authentication + Cloud Firestore).
 * Ao entrar no app, o Nuvem.kt baixa as colecoes do Firestore e preenche as listas abaixo;
 * as telas continuam lendo destas listas. Quando algo muda (cadastro, aviso, medidas...),
 * o Nuvem.kt grava no Firestore.
 *
 * Os dados de exemplo (para popular um banco vazio) estao em Semente.kt.
 */

enum class Papel { ALUNO, PROFESSOR, ADMIN }

class Usuario(
    var nome: String,
    var email: String,
    var matricula: String,
    var papel: Papel,
    var senha: String = "123456",
    var telefone: String = "(85) 99999-9999",
    var cadastro: String = "01/01/2000",
    var ativo: Boolean = true,
    var detalhe: String = "",      // area do professor / objetivo do aluno
    var avulso: Boolean = false,
    var idade: Int = 24,
    var peso: Double = 80.0,       // kg
    var altura: Double = 1.90,     // m
    var braco: Double = 34.0,      // cm
    var peito: Double = 98.0,      // cm
    var cintura: Double = 82.0     // cm
) {
    /** Id do documento em "usuarios" (matricula ou e-mail, em minusculas). */
    val id: String get() = matricula.trim().lowercase()

    /** Ids dos avisos ja lidos por este usuario (salvo em "usuarios/{id}"). */
    val avisosLidos = mutableSetOf<String>()
    val inicial: String get() = nome.trim().take(1).uppercase()
    val primeiroNome: String get() = nome.trim().substringBefore(" ")
    val tipoTexto: String
        get() = when (papel) {
            Papel.ALUNO -> if (avulso) "Avulso" else "Aluno"
            Papel.PROFESSOR -> "Professor"
            Papel.ADMIN -> "Administrador"
        }
    val subtitulo: String
        get() = when (papel) {
            Papel.ALUNO -> "Aluno · Matrícula $matricula"
            Papel.PROFESSOR -> "Professor · $detalhe"
            Papel.ADMIN -> "Administrador"
        }
    val statusTexto: String get() = if (ativo) "Ativo (Pagamento em Dia)" else "Desativado"
}

object Sessao {
    var usuario: Usuario? = null
    val papel: Papel get() = usuario?.papel ?: Papel.ALUNO
}

object UsuarioRepo {
    /** Preenchida com a colecao "usuarios" do Firestore. */
    val usuarios = mutableListOf<Usuario>()

    fun porMatricula(m: String): Usuario? = usuarios.firstOrNull { it.matricula.equals(m.trim(), true) }
    fun porEmail(e: String): Usuario? = usuarios.firstOrNull { it.email.equals(e.trim(), true) }
}

/** Regras de senha (iguais as da tela Criar/Redefinir senha do Figma). */
object SenhaRegras {
    fun valida(s: String) = s.length >= 9 && s.any { it.isUpperCase() } && s.any { it.isDigit() }
}

// ---------------- Avisos ----------------
class Aviso(val titulo: String, val mensagem: String, var lido: Boolean = false, var id: String = "", var criadoEm: Long = 0L)

object AvisoRepo {
    /** Preenchida com a colecao "avisos" do Firestore (mais novos primeiro). */
    val avisos = mutableListOf<Aviso>()
    val naoLidos: Int get() = avisos.count { !it.lido }
    fun marcarTodosLidos() = avisos.forEach { it.lido = true }
}

// ---------------- Aluno ----------------
class TreinoHoje(val titulo: String, val partes: String, val repeticoes: Int, val series: Int)
class Pagamento(val data: String, val titulo: String, val situacao: Int) // 0 = pago, 1 = recusado, 2 = atencao
class DiaTreino(val nome: String, val exercicios: List<String>)

object AlunoRepo {
    // Preenchidos com "treino/{aluno}" e "pagamentos" do Firestore.
    val treinosHoje = mutableListOf<TreinoHoje>()
    var treinosRealizados = 0
    var treinosMeta = 5
    val percentual: Int get() = if (treinosMeta == 0) 0 else treinosRealizados * 100 / treinosMeta

    val pagamentos = mutableListOf<Pagamento>()
    val dias = mutableListOf<DiaTreino>()
    val transacoes = mutableListOf<Pair<String, String>>()
}

/** Medidas do aluno (telas Evolucao e Evolucao/Edicao). */
object DadosRepo {
    var altura = 1.90   // metros
    var peso = 80.0     // kg
    var braco = 34.0    // cm
    var peito = 98.0    // cm
    var cintura = 82.0  // cm

    private val ptBr: Locale = Locale.forLanguageTag("pt-BR")
    fun imc(): Double = peso / (altura * altura)
    fun imcTexto(): String = String.format(Locale.US, "%.1f", imc())
    private fun num(v: Double): String = if (v % 1.0 == 0.0) v.toInt().toString() else String.format(ptBr, "%.1f", v)
    // tela Evolucao (ponto decimal, como no Figma)
    fun alturaLinha() = "Altura: " + String.format(Locale.US, "%.2fm", altura)
    fun pesoLinha() = "Peso: ${num(peso)}kg"
    fun bracoLinha() = "Braço: ${num(braco)} cm"
    fun peitoLinha() = "Peito: ${num(peito)} cm"
    fun cinturaLinha() = "Cintura: ${num(cintura)} cm"
    // tela Evolucao/Edicao (virgula decimal, como no Figma)
    fun alturaCampo() = String.format(ptBr, "%.2fm", altura)
    fun pesoCampo() = "${num(peso)}kg"
    fun bracoCampo() = "${num(braco)}cm"
    fun peitoCampo() = "${num(peito)}cm"
    fun cinturaCampo() = "${num(cintura)}cm"

    /** Converte "1,90m", "80kg", "34cm" em numero. Devolve null se for invalido. */
    fun ler(texto: String): Double? =
        texto.trim().lowercase().removeSuffix("kg").removeSuffix("cm").removeSuffix("m").trim()
            .replace(',', '.').toDoubleOrNull()
}

class Professor(val nome: String, val telefone: String, val email: String, val horarios: List<Pair<String, String>>)
class Modalidade(val nome: String, val valor: String, val horarios: List<Pair<String, String>>)
class Aparelho(val nome: String, val tipo: String, val subtipo: String?, val disponivel: Boolean)

object AcademiaRepo {
    /** Dias da semana, na ordem usada nos horarios. */
    val semana = listOf("Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo")

    // Preenchidos com as colecoes "professores", "modalidades" e "aparelhos" do Firestore.
    val professores = mutableListOf<Professor>()
    val modalidades = mutableListOf<Modalidade>()
    val aparelhos = mutableListOf<Aparelho>()
}

// ---------------- Admin ----------------
class ItemSimples(var titulo: String, var detalhe: String, var id: String = "")

object AdminRepo {
    // Colecoes "treinos_padrao" e "horarios_funcionamento" do Firestore.
    val treinos = mutableListOf<ItemSimples>()
    val horarios = mutableListOf<ItemSimples>()

    // Contagens calculadas a partir da colecao "usuarios".
    val alunos: Int get() = UsuarioRepo.usuarios.count { it.papel == Papel.ALUNO && !it.avulso }
    val professores: Int get() = UsuarioRepo.usuarios.count { it.papel == Papel.PROFESSOR }
    val avulsos: Int get() = UsuarioRepo.usuarios.count { it.avulso }
    // (ainda nao ha coleta de acessos no banco)
    val acessos = 203; val novosAlunos = 23
}

// ---------------- Professor ----------------
class AlunoProf(
    val id: String, val nome: String, val matricula: String, val objetivo: String, val cor: Int,
    val idade: Int = 24, val peso: Double = 78.0, val altura: Double = 1.78
) {
    val inicial: String get() = nome.take(1)
}
class Compromisso(val id: String, val dia: Int, val horario: String, val tipo: String, val aluno: String, val local: String)
class DiaAgenda(val letra: String, val numero: Int)
class EscalaDia(val dia: String, val horario: String, val folga: Boolean = false)
class ExercicioProf(var nome: String, var aparelho: String, var series: Int, var reps: Int, var carga: Double, var descanso: Int)
class TreinoProf(val letra: String, val titulo: String, val exercicios: MutableList<ExercicioProf>)

object ProfRepo {
    // Alunos = usuarios com papel ALUNO. Os demais dados vem de "compromissos", "escala" e "treino".
    val alunos = mutableListOf<AlunoProf>()
    val totalAlunos: Int get() = alunos.size

    val dias = listOf(DiaAgenda("D", 13), DiaAgenda("S", 14), DiaAgenda("T", 15), DiaAgenda("Q", 16),
        DiaAgenda("Q", 17), DiaAgenda("S", 18), DiaAgenda("S", 19))
    val diaDeHoje = 16
    val nomesDias = mapOf(13 to "Domingo", 14 to "Segunda-feira", 15 to "Terça-feira", 16 to "Quarta-feira",
        17 to "Quinta-feira", 18 to "Sexta-feira", 19 to "Sábado")

    val compromissos = mutableListOf<Compromisso>()
    val observacoes = mutableMapOf<String, String>()
    val iniciadas = mutableSetOf<String>()
    val concluidas = mutableSetOf<String>()

    val escala = mutableListOf<EscalaDia>()

    /** Ficha (A, B, C) do aluno aberto na tela Ficha de Treino; vem de "treino/{aluno}". */
    val treinosAluno = mutableListOf<TreinoProf>()
}
