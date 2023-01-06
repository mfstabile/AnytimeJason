package jason.asSemantics;

import jason.asSyntax.Literal;
import jason.asSyntax.Pred;
import jason.asSyntax.Structure;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.io.Serializable;


public class ActionExec implements Serializable {

    private static final long serialVersionUID = 1L;

    private Literal   action;
    private Intention intention;
    private boolean   result;
    private Literal   failureReason;
    private String    failureMsg;
    private int       iterCreated;
    private int       priority = Integer.MAX_VALUE;

    public ActionExec(Literal ac, Intention i) {
        action = ac;
        intention = i;
        result = false;
    }

    public ActionExec(Literal ac, Intention i, int ic, IntendedMeans im) {
        action = ac;
        intention = i;
        result = false;
        iterCreated = ic;
        Literal p1 = im.plan.getLabel().getAnnot("priority");
        if (p1 != null){
            priority = Integer.parseInt(p1.getTerm(0).toString());
        }
    }

    @Override
    public boolean equals(Object ao) {
        if (ao == null) return false;
        if (!(ao instanceof ActionExec)) return false;
        ActionExec a = (ActionExec)ao;
        return action.equals(a.action);
    }

    @Override
    public int hashCode() {
        return action.hashCode();
    }

    public Structure getActionTerm() {
        if (action instanceof Structure)
            return (Structure)action;
        else
            return new Structure(action);
    }

    public Intention getIntention() {
        return intention;
    }
    public boolean getResult() {
        return result;
    }
    public void setResult(boolean ok) {
        result = ok;
    }

    public void setFailureReason(Literal reason, String msg) {
        failureReason = reason;
        failureMsg    = msg;
    }
    public String getFailureMsg() {
        return failureMsg;
    }
    public Literal getFailureReason() {
        return failureReason;
    }

    public String toString() {
        return "<"+action+","+intention+","+result+">";
    }

    protected ActionExec clone() {
        ActionExec ae = new ActionExec((Pred)action.clone(), intention.clone());
        ae.result = this.result;
        return ae;
    }

    /** get as XML */
    public Element getAsDOM(Document document) {
        Element eact = (Element) document.createElement("action");
        eact.setAttribute("term", action.toString());
        eact.setAttribute("result", result+"");
        eact.setAttribute("intention", intention.getId()+"");
        return eact;
    }

    public Literal getAction() {
        return action;
    }

    public int compareTo(ActionExec o) {
        //smaller value means it goes first => more relevant
        try {
            int p1 = priority;
            int p2 = o.priority;

            if (p1 == Integer.MAX_VALUE && p2 != Integer.MAX_VALUE) {
                return 1;
            }else if(p1 != Integer.MAX_VALUE && p2 == Integer.MAX_VALUE) {
                return -1;
            }else if(p1 != Integer.MAX_VALUE && p2 != Integer.MAX_VALUE) {
                return p1-p2;
            }

            return iterCreated - o.iterCreated;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}
