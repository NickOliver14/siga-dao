# ADR 0001 — Acesso aos alunos pela interface `AlunoDAO`

## Contexto

No código inicial da atividade o `ServicoMatricula` montava os comandos SQL e chamava o `BancoSimulado` direto, tanto no `matricular` quanto no `gerarRelatorio`. Ou seja, a classe tinha duas responsabilidades(a regra de negócio e o acesso ao banco), a mesma string de SQL aparecia repetida nos dois métodos e a regra de negócio dependia de uma classe concreta em vez de uma abstração; eu registrei esses três problemas no `analise.md`.

## Decisão

Eu criei a interface `AlunoDAO` com as cinco operações que o enunciado pede: `inserir`, `buscarPorMatricula`, `listarTodos`, `atualizar` e `remover`. Deixei os nomes no vocabulário do domínio, sem tabela, coluna ou `INSERT`, pois quem usa a interface só precisa saber o que acontece com o aluno e não como isso é gravado. A matrícula do aluno ficou como a chave que identifica o registro em todas as operações.

## Consequências

Primeiro, o SQL saiu do `ServicoMatricula` e a duplicação sumiu junto, visto que o serviço agora só chama `inserir` e `listarTodos`. Segundo, qualquer forma de guardar os alunos(memória, banco, arquivo) entra como uma implementação nova da interface. Por fim, o custo é um arquivo a mais e uma indireção a mais para quem lê o código.

Fora que o contrato deixa algumas coisas em aberto: ele não diz o que fazer com matrícula repetida no `inserir` nem com matrícula inexistente no `atualizar`, e o `buscarPorMatricula` devolve `null` quando não acha o aluno. Na `AlunoDAOMemoria` os dois primeiros casos só substituem ou inserem sem aviso, logo quem fizer outra implementação precisa decidir isso e de preferência manter o mesmo comportamento. Além de que `buscarPorMatricula`, `atualizar` e `remover` ainda não são usados por ninguém no projeto.

## Alternativa descartada

Eu pensei em fazer uma interface mais próxima do `BancoSimulado`, com um método tipo `executar(String sql, String linha)` e outro `consultar(String sql)`. Em tese isso já tiraria a dependência da classe concreta, mas o SQL continuaria sendo montado dentro do `ServicoMatricula`; logo a regra de negócio ainda ia saber que existe um banco relacional por trás e não daria para trocar por uma implementação em memória sem mexer nela.
