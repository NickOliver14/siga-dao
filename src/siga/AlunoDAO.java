package siga;

import java.util.List;

/**
 * Contrato de persistência dos alunos, escrito com as operações do domínio
 * (inserir, buscar, listar, atualizar e remover) e sem nada de tabela, coluna
 * ou SQL nos nomes.
 *
 * <p>O {@link ServicoMatricula} depende só desta interface, logo trocar a forma
 * de guardar os alunos é criar outra implementação e passar ela pelo construtor
 * do serviço, sem alterar a regra de negócio (veja o ADR 0001 e o ADR 0002).</p>
 *
 * <p>A matrícula do aluno ({@link Aluno#getMatricula()}) é a chave que
 * identifica cada registro em todas as operações.</p>
 */
public interface AlunoDAO {

    /**
     * Guarda o aluno, usando a matrícula dele como chave.
     *
     * <p>O contrato não exige recusar matrícula repetida; na
     * {@link AlunoDAOMemoria} um segundo {@code inserir} com a mesma matrícula
     * substitui o aluno anterior sem aviso nenhum.</p>
     *
     * @param aluno aluno que vai ser guardado; não pode ser nulo e a matrícula
     *              dele precisa estar preenchida, pois é ela que identifica o
     *              registro depois
     */
    void inserir(Aluno aluno);

    /**
     * Procura o aluno pela matrícula.
     *
     * @param matricula matrícula do aluno no mesmo formato em que foi inserida
     *                  (ex.: {@code "2026001"}); a comparação é exata, ou seja,
     *                  diferencia espaços e zeros à esquerda
     * @return o aluno guardado com essa matrícula, ou {@code null} quando não
     *         existe nenhum(a interface não lança exceção nesse caso)
     */
    Aluno buscarPorMatricula(String matricula);

    /**
     * Devolve todos os alunos guardados.
     *
     * @return uma lista nova, que pode ser alterada por quem chamou sem mexer no
     *         que está guardado; vazia quando não tem nenhum aluno e sem ordem
     *         garantida(não é a ordem de inserção nem a da matrícula)
     */
    List<Aluno> listarTodos();

    /**
     * Substitui os dados do aluno que tem a mesma matrícula.
     *
     * <p>Como o {@link Aluno} é imutável, atualizar é guardar um objeto novo no
     * lugar do antigo. Na {@link AlunoDAOMemoria}, se a matrícula ainda não
     * existir o aluno é simplesmente inserido.</p>
     *
     * @param aluno aluno com os dados novos; não pode ser nulo e a matrícula
     *              dele indica qual registro vai ser substituído
     */
    void atualizar(Aluno aluno);

    /**
     * Remove o aluno com essa matrícula.
     *
     * @param matricula matrícula do aluno que vai ser removido; se não existir
     *                  nenhum aluno com ela a chamada não faz nada e não lança
     *                  exceção
     */
    void remover(String matricula);
}
