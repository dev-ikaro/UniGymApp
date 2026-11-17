# UniGym + Firebase — guia rápido

## Como está ligado
- **Authentication (e-mail/senha)**: login e cadastro. A matrícula vira e-mail (`2526133` → `2526133@unigym.app`). A senha fica só no Authentication.
- **Cloud Firestore**: todos os dados. Coleções: `usuarios`, `modalidades`, `professores`, `aparelhos`, `avisos`, `pagamentos`, `treino`, `treinos_padrao`, `horarios_funcionamento`, `compromissos`, `escala`.
- Código: `Nuvem.kt` (único arquivo que fala com o Firebase). As telas continuam lendo as listas de `Dados.kt`; após o login o app baixa o Firestore para elas e grava de volta cada alteração.
- `Semente.kt` tem os dados de exemplo (para popular o banco).

## Passos no console Firebase (projeto UniGym)
1. **Authentication → Sign-in method → E-mail/senha → Ativar.**
2. **Firestore → Regras** (para o trabalho/MVP):
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```
3. Confirme que o `app/google-services.json` é do mesmo projeto e tem o pacote `com.unigym.app`.

## Popular o banco (1ª vez)
Abra o app, na tela de login **segure o dedo na logo da Unifor**. Cria as contas de teste e grava os dados de exemplo. Depois entre com:

| Usuário | Senha | Perfil |
|---|---|---|
| admin | 123456 | Administrador |
| professor | 123456 | Professor |
| 20261234 | 123456 | Aluno |

(demais matrículas de aluno em `Semente.kt`, senha 123456)

## Versões (Meerkat 2024.3.2)
Não atualize o AGP. Plugin `google-services` 4.4.2 e Firebase BoM 33.16.0 (sem versões individuais nas libs).

## Limitações
- Não consegui compilar no Android Studio aqui; o código foi checado só por tipagem. Faça Sync + Build e me mande o erro se houver.
- Removi `Data/MainActivity.kt` (não compilava e não era usado).
- Recuperar senha: só funciona para contas criadas com e-mail real (avulso); contas por matrícula não têm caixa de e-mail.
- "Acessos" e "novos alunos" nos relatórios ainda são valores fixos.
- Regras permissivas (qualquer usuário logado lê/escreve). Para entrega final, restrinja por papel.
