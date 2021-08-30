package jason.stdlib.filter;

import jason.asSemantics.DefaultInternalAction;
import jason.asSemantics.InternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.Term;
import jason.stdlib.Manual;

import java.util.Collection;

/**
  <p>Internal action: <b><code>.reverse</code></b>.

  <p>Description: reverses strings or lists.

  <p>Parameters:<ul>
  <li>+ arg[0] (list or string): the string or list to be reversed.<br/>
  <li>+/- arg[1]: the result.
  </ul>

  <p>Examples:<ul>
  <li> <code>.reverse("abc",X)</code>: <code>X</code> unifies with "cba".
  <li> <code>.reverse("[a,b,c]",X)</code>: <code>X</code> unifies with "[c,b,a]".
  <li> <code>.reverse("[a,b,c|T]",X)</code>: <code>X</code> unifies with "[c,b,a|T]".
  </ul>

*/
@Manual(
        literal=".reverse(argument,result)",
        hint="reverses strings or lists",
        argsHint= {
                "the string or list to be reversed",
                "the resulting reversed string or list"
        },
        argsType= {
                "string or list",
                "string or list"
        },
        examples= {
                ".reverse(\"abc\",X): X unifies with \"cba\"",
                ".reverse(\"[a,b,c]\",X): X unifies with \"[c,b,a]\"",
                ".reverse(\"[a,b,c|T]\",X): X unifies with \"[c,b,a|T]\""
        },
        seeAlso= {
                "jason.stdlib.concat",
                "jason.stdlib.delete",
                "jason.stdlib.length",
                "jason.stdlib.member",
                "jason.stdlib.sort",
                "jason.stdlib.shuffle",
                "jason.stdlib.substring",
                "jason.stdlib.nth",
                "jason.stdlib.max",
                "jason.stdlib.min",
                "jason.stdlib.difference",
                "jason.stdlib.intersection",
                "jason.stdlib.union"
        }
    )
@SuppressWarnings("serial")
public class create extends DefaultInternalAction {

    private static InternalAction singleton = null;
    public static InternalAction create() {
        if (singleton == null)
            singleton = new create();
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
        System.out.println(args[0]);
        System.out.println(args[1]);
        System.out.println("Terms:");
        for (Collection<Term> condition: (Collection<Collection<Term>>)args[2]) {
            Term[] cond = condition.toArray(new Term[3]);
            System.out.println(cond[0]+ "" + cond[1]+ "" + cond[2]);
        }
        System.out.println("End Terms");


        return true;
        //        checkArguments(args);
//
////        args[0].isString();
////        args[1].isNumeric();
////        args[3].
//
//
//
//        if (args[0].isList()) {
//            // list reverse
//            if (!args[1].isVar() && !args[1].isList())
//                throw JasonException.createWrongArgument(this,"last argument '"+args[1]+"' must be a list or a variable.");
//
//            return un.unifies(((ListTerm)args[0]).reverse(), args[1]);
//
//        } else {
//            // string reverse
//            if (!args[1].isVar() && !args[1].isString())
//                throw JasonException.createWrongArgument(this,"last argument '"+args[1]+"' must be a string or a variable.");
//            if (!args[0].isString())
//                throw JasonException.createWrongArgument(this,"first argument of .reverse '"+args[0]+"' must be a string or a list");
//
//            String vl = ((StringTerm)args[0]).getString();
//            return un.unifies(new StringTermImpl(new StringBuilder(vl).reverse().toString()), args[1]);
//        }
    }
}
