package siga;

import java.util.List;

/**
 * Regra de negócio da matrícula: valida o aluno antes de guardar e monta o
 * relatório da turma.
 *
 * <p>A classe não tem SQL nem sabe como os alunos são guardados, pois todo
 * acesso a dados passa pelo {@link AlunoDAO} recebido no construtor.</p>
 */
public class ServicoMatricula {

    private final AlunoDAO dao;   // depende da ABSTRAÇÃO

    /**
     * Cria o serviço usando o DAO informado para guardar e listar os alunos.
     *
     * @param dao implementação de {@link AlunoDAO} que o serviço vai usar(no
     *            {@code Main} é a {@link AlunoDAOMemoria}); não pode ser nulo,
     *            mas o construtor não confere isso, então o erro só aparece no
     *            primeiro {@link #matricular(Aluno)} ou
     *            {@link #gerarRelatorio()}
     */
    public ServicoMatricula(AlunoDAO dao) {   // injeção de dependência
        this.dao = dao;
    }

    /**
     * Valida a média do aluno e, se ela for aceita, guarda o aluno no DAO.
     *
     * <p>A única validação é a média não ser negativa: zero é aceito e não
     * existe limite superior(uma média {@code 11.0} passa). O método não
     * imprime nada na tela.</p>
     *
     * @param aluno aluno que vai ser matriculado; não pode ser nulo
     * @throws IllegalArgumentException se a média do aluno for menor que
     *                                  {@code 0}, com a mensagem
     *                                  {@code "Média inválida"}; nesse caso
     *                                  nada é guardado
     * @throws NullPointerException     se {@code aluno} for nulo
     */
    public void matricular(Aluno aluno) {
        if (aluno.getMedia() < 0) {           // só regra de negócio
            throw new IllegalArgumentException("Média inválida");
        }
        dao.inserir(aluno);                   // não sabe como é persistido
    }

    /**
     * Imprime na saída padrão o relatório com todos os alunos do DAO.
     *
     * <p>Imprime o cabeçalho {@code === Relatório de Alunos ===} e depois uma
     * linha por aluno no formato do {@link Aluno#toString()}, na ordem que o
     * {@link AlunoDAO#listarTodos()} devolver. Sem alunos sai só o
     * cabeçalho.</p>
     */
    public void gerarRelatorio() {
        // Duplicação: o mesmo acesso a dados aparece aqui de novo.

        List<Aluno> alunos = this.dao.listarTodos();

        System.out.println("=== Relatório de Alunos ===");
        for (Aluno aluno : alunos) {
            System.out.println(aluno);
        }
    }
}
