package jason.infra.anytimeStructures;

import jason.asSyntax.Literal;

public class PerceptionFilter {

    private PerceptionFilterCondition[] conditions;

    private String nome;

    private int priority;

    public PerceptionFilter(PerceptionFilterCondition[] conditions, String nome, int priority) {
        this.conditions = conditions;
        this.nome = nome;
        this.priority = priority;
    }

    public PerceptionFilterCondition[] getConditions() {
        return conditions;
    }

    public String getNome() {
        return nome;
    }

    public int getPriority() {
        return priority;
    }
    
    public boolean matches(Literal perception){
        for (int i = 0; i < conditions.length; i++) {
            if(!conditions[i].matches(perception)){
                return false;
            }
        }
        return true;
    }
}
