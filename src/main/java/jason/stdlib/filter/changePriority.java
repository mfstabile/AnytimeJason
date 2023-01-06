package jason.stdlib.filter;

import jason.asSemantics.DefaultInternalAction;
import jason.asSemantics.InternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.Term;

@SuppressWarnings("serial")
public class changePriority extends DefaultInternalAction {

    private static InternalAction singleton = null;
    public static InternalAction create() {
        if (singleton == null)
            singleton = new changePriority();
        return singleton;
    }

    @Override public int getMinArgs() {
        return 2;
    }
    @Override public int getMaxArgs() {
        return 2;
    }

    @Override
    public Object execute(TransitionSystem ts, Unifier un, Term[] args) throws Exception {
        try {
            String name = args[0].toString();
            int priority = Integer.parseInt(args[1].toString());

            ts.getAg().getPfc().changePriority(name, priority);

            return true;
        }catch (Exception e){
            return false;
        }
    }
}
