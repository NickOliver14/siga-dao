package siga;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementação do {@link AlunoDAO} que guarda os alunos em um
 * {@code HashMap} interno, usando a matrícula como chave.
 *
 * <p>Nada é gravado em disco nem em banco: os alunos ficam só na memória e se
 * perdem quando o programa termina. Cada instância tem o seu próprio mapa, logo
 * dois objetos desta classe não enxergam os alunos um do outro.</p>
 */
public class AlunoDAOMemoria implements AlunoDAO {

    private final Map<String, Aluno> armazem = new HashMap<>();

    /**
     * {@inheritDoc}
     *
     * <p>Se já existir um aluno com a mesma matrícula ele é substituído.</p>
     *
     * @throws NullPointerException se {@code aluno} for nulo
     */
    @Override
    public void inserir(Aluno aluno) {
        armazem.put(aluno.getMatricula(), aluno);
    }

    /** {@inheritDoc} */
    @Override
    public Aluno buscarPorMatricula(String matricula) {
        return armazem.get(matricula);
    }

    /**
     * {@inheritDoc}
     *
     * <p>A ordem é a do {@code HashMap}, então pode mudar conforme os alunos
     * que foram inseridos.</p>
     */
    @Override
    public List<Aluno> listarTodos() {
        return new ArrayList<>(armazem.values());
    }

    /**
     * {@inheritDoc}
     *
     * <p>Faz o mesmo que o {@link #inserir(Aluno)}: se a matrícula não existir
     * o aluno é inserido, sem erro.</p>
     *
     * @throws NullPointerException se {@code aluno} for nulo
     */
    @Override
    public void atualizar(Aluno aluno) {
        armazem.put(aluno.getMatricula(), aluno);
    }

    /** {@inheritDoc} */
    @Override
    public void remover(String matricula) {
        armazem.remove(matricula);
    }
}
