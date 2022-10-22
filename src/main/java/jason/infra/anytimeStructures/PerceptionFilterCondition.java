package jason.infra.anytimeStructures;

import jason.asSyntax.Literal;

public class PerceptionFilterCondition {

    private int index;

    private FilterOperator comparator;

    private String parameterS;
    private Double parameterN;

    private boolean isNumber;

    public PerceptionFilterCondition(int index, FilterOperator comparator, String parameter) {
        this.index = index;
        this.comparator = comparator;
        this.parameterS = parameter;
        try {
            parameterN = Double.parseDouble(parameter);
            isNumber = true;
        }catch (Exception e){
            if (comparator!=FilterOperator.EQ && comparator!=FilterOperator.NE){
                System.out.println("Using numeric comparison on string on perception filter");
                //TODO: Add exception
            }
        };
    }

    public int getIndex() {
        return index;
    }

    public FilterOperator getComparator() {
        return comparator;
    }

    public String getParameterString() {
        return parameterS;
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

        if(isNumber){
            try {
                double termD = Double.parseDouble(term);
                switch (comparator) {
                    case EQ:
                        return termD == parameterN;
                    case NE:
                        return termD != parameterN;
                    case GE:
                        return termD >= parameterN;
                    case GT:
                        return termD > parameterN;
                    case LE:
                        return termD <= parameterN;
                    case LT:
                        return termD < parameterN;
                }
            }catch (Exception e){
                return false;
            }
        }
        else{//is String
            switch (comparator){
                case EQ:
                    return term.equals(parameterS);
                case NE:
                    return !term.equals(parameterS);
                case BG:
                    return term.startsWith(parameterS);
                default:
                    System.out.println("wrong comparator, returning false");
            }
        }
        return false;
    }

    public String toString(){
        String text = "["+index + "," + comparator.toString() + "," + parameterS +"]";
        return text;
    }
}
