# siga-dao

## 1. O que é isto

É uma versão simplificada do SIGA em que eu tirei o acesso a dados de dentro da regra de negócio aplicando o padrão DAO. Ele matricula os alunos recusando quem tem média negativa e depois imprime um relatório com todos os matriculados.

## 2. Como eu executo?

Requer **JDK 17 ou superior**. Nada além disso: sem Maven, sem internet.

```bash
javac -encoding UTF-8 -d bin src/siga/*.java
java -cp bin siga.Main
```

Saída esperada:

```
=== SIGA - Atividade de Persistência e DAO (código inicial) ===


=== Relatório de Alunos ===
2026001 - Maria Silva (média 8.5)
2026002 - João Souza (média 6.0)

Regra de negócio funcionou: Média inválida
```

Para gerar a documentação navegável:

```bash
javadoc -d docs/api -sourcepath src -encoding UTF-8 siga
```

## 3. Como está organizado?

```
siga-dao/
├── README.md                  este documento(explica o projeto e como rodar)
├── exercicio.md               enunciado com as cinco etapas da atividade
├── analise.md                 minha resposta da etapa 1 sobre as violações de SRP e DIP
├── docs/adr/                  registros das duas decisões principais da refatoração
└── src/siga/
    ├── Aluno.java             entidade com os dados do aluno(não foi alvo da refatoração)
    ├── AlunoDAO.java          interface com as operações do domínio, logo o serviço não fica preso ao banco
    ├── AlunoDAOMemoria.java   implementação do DAO com HashMap(os alunos somem quando o programa termina)
    ├── BancoSimulado.java     simulador de banco do código inicial(hoje nenhuma classe usa)
    ├── ServicoMatricula.java  regra de negócio; valida a média e monta o relatório
    └── Main.java              demonstração que matricula dois alunos e testa a média inválida
```

A pergunta que eu quis responder com esse diagrama é: do que o `ServicoMatricula` depende, e o que eu preciso fazer para trocar a forma de guardar os alunos sem mexer nele?

```mermaid
classDiagram
    class ServicoMatricula {
        -AlunoDAO dao
        +matricular(Aluno) void
        +gerarRelatorio() void
    }
    class AlunoDAO {
        <<interface>>
        +inserir(Aluno) void
        +buscarPorMatricula(String) Aluno
        +listarTodos() List~Aluno~
        +atualizar(Aluno) void
        +remover(String) void
    }
    class AlunoDAOMemoria {
        -Map~String, Aluno~ armazem
    }
    ServicoMatricula ..> AlunoDAO : recebe pelo construtor
    ServicoMatricula --> Aluno : valida a média
    AlunoDAO <|.. AlunoDAOMemoria
    Main ..> AlunoDAOMemoria : escolhe a implementação
    Main ..> ServicoMatricula : cria e usa
```

O `ServicoMatricula` só conhece a interface `AlunoDAO` e quem escolhe a implementação é o `Main`.

## 4. Quais decisões de projeto foram tomadas?

| Decisão | Por quê | Registro |
|---|---|---|
| Tirei o SQL do `ServicoMatricula` | antes a mesma classe validava o aluno e montava o SQL, além de que a string do SQL estava repetida | `analise.md` |
| Interface `AlunoDAO` com as operações do domínio | a regra de negócio não precisa saber se os alunos ficam em memória, em banco ou em arquivo | [ADR 0001](docs/adr/0001-interface-alunodao-com-vocabulario-do-dominio.md) |
| `ServicoMatricula` recebe o `AlunoDAO` pelo construtor | trocar a implementação passou a ser alterar o `Main` e não a regra de negócio | [ADR 0002](docs/adr/0002-dao-injetado-pelo-construtor-do-servico.md) |
| `AlunoDAOMemoria` com `HashMap` usando a matrícula como chave | é o que a etapa 3 pede e deixa o projeto rodar sem banco | `exercicio.md`, etapa 3 |

## 5. O que ainda não está pronto?

- A troca de implementação não está demonstrada no `Main` (etapa 5 do `exercicio.md`), pois só existe a `AlunoDAOMemoria`; o `AlunoDAOBanco` opcional não foi feito e o `BancoSimulado` ficou sem uso.
- Não tem persistência real. Os alunos ficam no `HashMap` e se perdem quando o programa termina.
- O `inserir` com uma matrícula que já existe substitui o aluno sem aviso, e o `atualizar` com uma matrícula que não existe insere(os dois fazem o mesmo `put`).
- A única validação é a média negativa; média acima de 10, `NaN`, nome vazio ou matrícula nula passam.
- O `gerarRelatorio` imprime direto no `System.out`, então a saída do relatório ainda é atribuição do serviço.

## 6. Sobre os dez avisos do Javadoc

Quando eu rodo o `javadoc` aparecem dez avisos:

- construtor do `Aluno` (só copia os parâmetros para os atributos)
- `getNome`, `getMatricula` e `getMedia` do `Aluno` (só devolvem o valor)
- `@param` do `sql` e da `linha` no `executar` e `@param` do `sql` e `@return` no `consultar`, do `BancoSimulado`
- classe `Main` e o método `main` (é a demonstração que roda tudo em sequência)
