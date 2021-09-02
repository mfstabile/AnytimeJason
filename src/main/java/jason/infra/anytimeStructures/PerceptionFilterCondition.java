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
        String term = null;
        if(index==0){
            term = perception.getFunctor();
        }else{
            if(perception.getArity()<index){
                return false;
            }
            term = perception.getTerm(index-1).toString();
        }

        try{
            double termD = Double.parseDouble(term);
            switch (comparator){
                case EQ:
                    return termD==Double.parseDouble(parameter);
                case NE:
                    return termD!=Double.parseDouble(parameter);
                case GE:
                    return termD>=Double.parseDouble(parameter);
                case GT:
                    return termD>Double.parseDouble(parameter);
                case LE:
                    return termD<=Double.parseDouble(parameter);
                case LT:
                    return termD<Double.parseDouble(parameter);
            }
        }catch(Exception e){
            switch (comparator){
                case EQ:
                    return term.equals(parameter);
                case NE:
                    return !term.equals(parameter);
                default:
                    System.out.println("comparator errado");
            }
        }
        return false;
    }

    public String toString(){
        String text = "["+index + "," + comparator.toString() + "," + parameter +"]";
        return text;
    }
}
