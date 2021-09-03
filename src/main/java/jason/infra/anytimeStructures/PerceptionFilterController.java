package jason.infra.anytimeStructures;

import jason.asSyntax.Literal;
import jason.infra.centralised.CentralisedEnvironment;

import java.util.*;
import java.util.logging.Logger;

public class PerceptionFilterController {

    Collection<Literal> perceptions;
    Collection<Literal> delayedPerceptions = new ArrayDeque<>();
    TreeMap<Integer,PerceptionFilter> perceptionFilters = new TreeMap<>();
    HashMap<String,PerceptionFilter> filtersByName = new HashMap<>();
    Iterator<PerceptionFilter> filterIterator = perceptionFilters.values().iterator();

    PerceptionFilter currentPerceptionFilter=null;

    private static Logger logger = Logger.getLogger(CentralisedEnvironment.class.getName());

    public void setPerceptions(Collection<Literal> perceptionList){
        this.perceptions = perceptionList;
        delayedPerceptions = new ArrayDeque<>();
        filterIterator = perceptionFilters.values().iterator();
        while(filterIterator.hasNext()) {
            currentPerceptionFilter = filterIterator.next();
            if (currentPerceptionFilter.isActive()) {
                System.out.println("Using filter:" + currentPerceptionFilter.getName());
                return;
            }
        }
        if(!filterIterator.hasNext()){
            currentPerceptionFilter = null;
        }
    }

    public boolean hasNext(){
        return !perceptions.isEmpty() || !delayedPerceptions.isEmpty();
    }

    public void addFilter(PerceptionFilter pf){
        perceptionFilters.put(pf.getPriority(),pf);
        filtersByName.put(pf.getName(),pf);

        System.out.println("adding filter:"+pf.toString());
    }

    public void disableFilter(String name){
        filtersByName.get(name).setActive(false);
    }

    public void enableFilter(String name){
        filtersByName.get(name).setActive(true);
    }

    public boolean deleteFilter(String name){
        if(!filtersByName.containsKey(name)){
            return false;
        }
        int priority = filtersByName.get(name).getPriority();
        filtersByName.remove(name);
        perceptionFilters.remove(priority);
        return true;
    }

    public void changePriority(String name, int newPriority){
        PerceptionFilter pf = filtersByName.get(name);
        int currentPriority = pf.getPriority();
        pf.setPriority(newPriority);
        perceptionFilters.remove(currentPriority);
        perceptionFilters.put(newPriority,pf);
    }

    public Literal getPerception(){
        if(!perceptions.isEmpty()){
            if(currentPerceptionFilter==null){
                Literal p = perceptions.stream().findFirst().get();
                perceptions.remove(p);
                return p;
            }

            Literal nextPerception = perceptions.stream().findFirst().get();
            perceptions.remove(nextPerception);
            if (currentPerceptionFilter.matches(nextPerception)) {
                return nextPerception;
            } else {
                delayedPerceptions.add(nextPerception);
                return getPerception();
            }
        }else{
            if (!delayedPerceptions.isEmpty()){
                perceptions = delayedPerceptions;
                delayedPerceptions = new LinkedList<>();

                boolean hasFilter = false;
                while(filterIterator.hasNext()) {
                    currentPerceptionFilter = filterIterator.next();
                    if (currentPerceptionFilter.isActive()) {
                        hasFilter=true;
                        break;
                    }
                }
                if(!hasFilter){
                    currentPerceptionFilter = null;
                }
                return getPerception();
            }
        }

        return null;
    }
}
