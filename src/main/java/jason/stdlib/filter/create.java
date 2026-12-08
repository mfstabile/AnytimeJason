package jason.stdlib.filter;

import jason.asSemantics.DefaultInternalAction;
import jason.asSemantics.InternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.Term;
import jason.infra.anytimeStructures.FilterOperator;
import jason.infra.anytimeStructures.PerceptionFilter;
import jason.infra.anytimeStructures.PerceptionFilterCondition;

import java.util.Collection;

@SuppressWarnings("serial")
public class create extends DefaultInternalAction {

    private static InternalAction singleton = null;
    public static InternalAction create() {
        if (singleton == null)
            singleton = new create();
        return singleton;
    }

    @Override public int getMinArgs() {
        return 3;
    }
    @Override public int getMaxArgs() {
        return 3;
    }

    @Override
    public Object execute(TransitionSystem ts, Unifier un, Term[] args) throws Exception {
        String name = args[0].toString();
        int priority = Integer.parseInt(args[1].toString());

        PerceptionFilterCondition[] pfca = new PerceptionFilterCondition[((Collection<Collection<Term>>)args[2]).size()];
        int i = 0;
        for (Collection<Term> condition: (Collection<Collection<Term>>)args[2]) {
            Term[] cond = condition.toArray(new Term[3]);
            int index = Integer.parseInt(cond[0].toString());
            FilterOperator fo = null;
            switch (cond[1].toString().toLowerCase()){
                case "eq":
                    fo = FilterOperator.EQ;
                    break;
                case "ne":
                    fo = FilterOperator.NE;
                    break;
                case "bg":
                    fo = FilterOperator.BG;
                    break;
                case "gt":
                    fo = FilterOperator.GT;
                    break;
                case "ge":
                    fo = FilterOperator.GE;
                    break;
                case "lt":
                    fo = FilterOperator.LT;
                    break;
                case "le":
                    fo = FilterOperator.LE;
                    break;
            }
            String parameter = cond[2].toString();
            if(parameter.startsWith("\"") && parameter.endsWith("\"")){
                parameter = parameter.substring(1, parameter.length()-1);
            }
            PerceptionFilterCondition pfc = new PerceptionFilterCondition(index,fo,parameter);
            pfca[i] = pfc;
            i++;
        }
        PerceptionFilter pf = new PerceptionFilter(name,priority,pfca);
        ts.getAg().getPfc().addFilter(pf);

        return true;
    }
}
