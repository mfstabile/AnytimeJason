package jason.infra.anytimeStructures;

import jason.asSyntax.Literal;

public class PerceptionFilterCondition {

    private int index;

    private FilterOperator comparator;

    private String parameter;

    public PerceptionFilterCondition(int index, FilterOperator comparator, String parameter) {
        this.index = index;
        this.comparator = comparator;
        this.parameter = parameter;
    }

    public int getIndex() {
        return index;
    }

    public FilterOperator getComparator() {
        return comparator;
    }

    public String getParameter() {
        return parameter;
    }

    public boolean matches(Literal perception){
        if(perception.getTerm(index).isNumeric()){
            double term = Double.parseDouble(perception.getTerm(index).toString());
            switch (comparator){
                case EQ:
                    return term==Double.parseDouble(parameter);
                case NE:
                    return term!=Double.parseDouble(parameter);
                case GE:
                    return term>=Double.parseDouble(parameter);
                case GT:
                    return term>Double.parseDouble(parameter);
                case LE:
                    return term<=Double.parseDouble(parameter);
                case LT:
                    return term<Double.parseDouble(parameter);
            }
        }else if(perception.getTerm(index).isString()){
            String term = perception.getTerm(index).toString();

            switch (comparator){
                case EQ:
                    return term.contentEquals(parameter);
                case NE:
                    return !term.contentEquals(parameter);
                default:
                    System.out.println("comparator errado");
            }
        }else{
            System.out.println("vish");
        }
        return false;
    }
}
