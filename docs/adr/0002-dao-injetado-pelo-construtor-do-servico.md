# ADR 0002 — `ServicoMatricula` recebe o `AlunoDAO` pelo construtor

## Contexto

Mesmo com a interface `AlunoDAO` criada(ADR 0001), o `ServicoMatricula` ainda precisava de alguma implementação para funcionar. Se ele mesmo escolhesse qual usar, a regra de negócio continuaria presa a uma classe concreta e o problema de DIP que eu anotei no `analise.md` só mudaria de lugar, pois trocar a forma de guardar os alunos ainda exigiria alterar o serviço.

## Decisão

Eu fiz o `ServicoMatricula` guardar só um atributo do tipo `AlunoDAO` e receber ele pelo construtor. Também implementei a `AlunoDAOMemoria`, que guarda os alunos em um `HashMap` com a matrícula como chave, e deixei a escolha dela para o `Main`, que cria o serviço com `new ServicoMatricula(new AlunoDAOMemoria())`. Com isso o serviço ficou só com a regra de negócio(recusar média negativa) e a montagem do relatório.

## Consequências

Primeiro, trocar a implementação passou a ser alterar uma linha no `Main`, sem tocar no `ServicoMatricula`. Segundo, o serviço pode ser testado com um DAO falso ou com a própria `AlunoDAOMemoria`, sem banco nenhum. Por fim, quem cria o serviço agora é obrigado a informar o DAO, e o construtor não confere se ele é nulo; logo um `null` passa e o erro só aparece no primeiro uso.

Honestamente a troca ainda não está demonstrada no `Main` (a etapa 5 do `exercicio.md`), pois só existe a `AlunoDAOMemoria` e o `BancoSimulado` ficou sem nenhuma classe usando ele. Além de que o `gerarRelatorio` imprime direto no `System.out`, então a saída do relatório ainda está dentro do serviço.

## Alternativa descartada

Eu considerei deixar o `ServicoMatricula` criar a `AlunoDAOMemoria` com `new` no próprio atributo, já que hoje é a única implementação. Isso tiraria o SQL do serviço do mesmo jeito, mas ele continuaria vinculado à classe concreta; ou seja, para usar uma `AlunoDAOBanco` no futuro eu teria que alterar a regra de negócio, que é justamente o que a atividade pede para evitar.
