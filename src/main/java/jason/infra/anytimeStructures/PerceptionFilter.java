package jason.infra.anytimeStructures;

import jason.asSyntax.Literal;

public class PerceptionFilter {

    private PerceptionFilterCondition[] conditions;

    private String name;

    private int priority;

    private boolean active;

    public PerceptionFilter(String name, int priority, PerceptionFilterCondition[] conditions) {
        this.conditions = conditions;
        this.name = name;
        this.priority = priority;
        active = true;
    }

    public PerceptionFilterCondition[] getConditions() {
        return conditions;
    }

    public String getName() {
        return name;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean matches(Literal perception){
        for (int i = 0; i < conditions.length; i++) {
            if(!conditions[i].matches(perception)){
                return false;
            }
        }
        return true;
    }

    public String toString(){
        String text = name + "-" + priority + "-";
        for (int i = 0; i < conditions.length; i++) {
            text+=conditions[i].toString();
        }
        return text;
    }
}
