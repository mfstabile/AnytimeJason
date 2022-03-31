package jason.infra.anytimeStructures;

import org.apache.commons.math3.analysis.interpolation.LinearInterpolator;
import org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction;
import org.apache.commons.math3.random.EmpiricalDistribution;
import org.apache.commons.math3.util.Pair;

import java.util.*;
import java.util.stream.Collectors;

public class AnytimeCompiler {

    private AnytimeProfiler ap = null;
    private HashMap<String, EmpiricalDistribution> distributionMap = new HashMap<>();
    private PolynomialSplineFunction psfActionOccurrence = null;
    private HashMap<String,Double> meanTime = new HashMap<>();
    private HashMap<String,Double> maxOccurrence = new HashMap<>();
    private HashMap<String,Double> setupTime = new HashMap<>();
    public HashMap<String,Long> allocationTimeMap = new HashMap<>();
    private double maxAllocation;

    public AnytimeCompiler(AnytimeProfiler ap){
        //Creating Empirical Distributions for the profiled data
        this.ap = ap;
        for(Map.Entry<String, ArrayList<Long>> entry : ap.getTimeMap().entrySet()) {
            String key = entry.getKey();
            ArrayList<Long> value = entry.getValue();
            EmpiricalDistribution ep = new EmpiricalDistribution(value.size());
            ep.load(value.stream().mapToDouble(d->d).toArray());
            distributionMap.put("time"+key,ep);
        }
        for(Map.Entry<String, ArrayList<Integer>> entry : ap.getOccurrenceMap().entrySet()) {
            String key = entry.getKey();
            ArrayList<Integer> value = entry.getValue();
            EmpiricalDistribution ep = new EmpiricalDistribution(value.size());
            ep.load(value.stream().mapToDouble(d->d).toArray());
            distributionMap.put("occurrence"+key,ep);
        }

        //Creating the Linear Interpolator used for the act quality function

        ArrayList<Integer> actions = ap.getOccurrenceMap().get("action");

        EmpiricalDistribution ep = new EmpiricalDistribution(actions.size());
        ep.load(actions.stream().mapToDouble(d->d).toArray());

        List<Integer> uniqueActionOccurrences = actions.stream().distinct().collect(Collectors.toList());
        uniqueActionOccurrences.sort(Comparator.naturalOrder());

        List<Double> uniqueActionOccurrencesCDF = new ArrayList<>();

        for (int i = 0; i < uniqueActionOccurrences.size(); i++) {
            int current = uniqueActionOccurrences.get(i);
            double prob = ep.cumulativeProbability(current);
            uniqueActionOccurrencesCDF.add(i,prob);
        }
        LinearInterpolator linearInterpolator = new LinearInterpolator();
        psfActionOccurrence = linearInterpolator.interpolate(uniqueActionOccurrences.stream().mapToDouble(i->i).toArray(), uniqueActionOccurrencesCDF.stream().mapToDouble(Double::doubleValue).toArray());

        //Calculating the means and percentiles used in the optimization
        meanTime.put("belief",(getNumericalMean("timepercept")/1000));
        meanTime.put("message",getNumericalMean("timemessage")/1000);
        meanTime.put("deliberate",(getNumericalMean("timeevent")/1000));
        meanTime.put("act",getNumericalMean("timeaction")/1000);

        maxOccurrence.put("belief",get95ICP("occurrencepercepts"));
        maxOccurrence.put("message",get95ICP("occurrencemessages"));
        maxOccurrence.put("deliberate",get95ICP("occurrenceevents"));
        maxOccurrence.put("act",(double)Collections.max(actions));

//        setupTime.put("belief",getNumericalMean("timeclearPercepts")/1000);
        setupTime.put("belief",getNumericalMean("timeclearPercepts")*1/1000);
        setupTime.put("message",getNumericalMean("timecheckMail")/1000);

        System.out.println("belief:" + (getNumericalMean("timepercept")/1000));
        System.out.println("message:" + getNumericalMean("timemessage")/1000);
        System.out.println("deliberate:" + (getNumericalMean("timeevent")/1000));
        System.out.println("act:" + getNumericalMean("timeaction")/1000);

        System.out.println("maxOc belief:"+get95ICP("occurrencepercepts"));
        System.out.println("maxOc message:"+get95ICP("occurrencemessages"));
        System.out.println("maxOc deliberate:"+get95ICP("occurrenceevents"));
        System.out.println("maxOc act:"+(double)Collections.max(actions));

        System.out.println("setup belief:"+getNumericalMean("timeclearPercepts")/1000);
        System.out.println("setup message:"+getNumericalMean("timecheckMail")/1000);

        maxAllocation = maxAllocation();
    }

    private double maxAllocation(){
        double perceptsTime = maxOccurrence.get("belief")*meanTime.get("belief") + setupTime.get("belief");
        double messagesTime = maxOccurrence.get("message")*meanTime.get("message") + setupTime.get("message");
        double deliberateTime = maxOccurrence.get("deliberate")*meanTime.get("deliberate");
        double actTime = maxOccurrence.get("act")*meanTime.get("act");

        return perceptsTime+messagesTime+deliberateTime+actTime;
    }

    public HashMap<String,Long> getAllocationTimeMap(){
        return allocationTimeMap;
    }

    private double getNumericalMean(String key){
        double answer = 0;
        try{
            answer = distributionMap.get(key).getNumericalMean();
        }catch (Exception e){
            System.out.println("No information available on key: " + key);
            answer = 0;
        }
        return answer;
    }

    private double get95ICP(String key){
        double answer = 0;
        try{
            answer = distributionMap.get(key).inverseCumulativeProbability(0.95);
        }catch (Exception e){
            System.out.println("No information available on key: " + key);
            answer = 0;
        }
        return answer;
    }

    public void calculateExecutionTimes(int responseTimeMillis, double perceptionLimit, double deliberateLimit, double perceptionLimiMax, double deliberateLimitMax) {
        int responseTimeMicro = (responseTimeMillis*1000);

        if(responseTimeMicro > maxAllocation){
            int remaining = responseTimeMicro-(int)maxAllocation;

            double perceptsTime = maxOccurrence.get("belief")*meanTime.get("belief") + setupTime.get("belief");
            double messagesTime = maxOccurrence.get("message")*meanTime.get("message") + setupTime.get("message");
            double deliberateTime = maxOccurrence.get("deliberate")*meanTime.get("deliberate");
            double actTime = maxOccurrence.get("act")*meanTime.get("act");

            double perceptsProportion = perceptsTime/maxAllocation;
            double messagesProportion = messagesTime/maxAllocation;
            double deliberateProportion = deliberateTime/maxAllocation;
            double actProportion = actTime/maxAllocation;

            double perceptsAllocation = perceptsTime + (remaining*perceptsProportion);
            double messagesAllocation = messagesTime + (remaining*messagesProportion);
            double deliberateAllocation = deliberateTime + (remaining*deliberateProportion);
            double actAllocation = actTime + (remaining*actProportion);

            allocationTimeMap = new HashMap<>();
            allocationTimeMap.put("perception",(long)(perceptsAllocation)*1000);
            allocationTimeMap.put("message",(long)(messagesAllocation)*1000);
            allocationTimeMap.put("deliberation",(long)(deliberateAllocation)*1000);
            allocationTimeMap.put("action",(long)(actAllocation)*1000);
            printAllocation();
            return;
        }

        //Calculating belief and message time allocation
        calculatePerceptionAllocation(responseTimeMicro);

        //Calculating best time allocation via epsilon-method
        double maximumAQuality = 0;
        int bestP = -1;
        int bestD = -1;
        int bestA = -1;

        for (int allocP = responseTimeMicro; allocP > 0; allocP--) {

            int remaining = responseTimeMicro - allocP;

            double qP = perceptionQuality(allocP);

            if(qP<perceptionLimit){
                break;
            }

            for (int allocD = remaining; allocD > 0; allocD--) {

                int allocA = remaining - allocD;

                double qD = deliberationQuality(allocD, qP);

                if (qD < deliberateLimit) {
                    break;
                }
                double qA = actionQuality(allocA, qD);

                if (qA > maximumAQuality && qP>=perceptionLimit && qD >= deliberateLimit && qP <= perceptionLimiMax && qD <= deliberateLimitMax) {
                    maximumAQuality = qA;
                    bestP = allocP;
                    bestD = allocD;
                    bestA = allocA;
                }
            }
        }
        Pair<Integer, Integer> perceptionAllocation = perceptsAlloc.get(bestP);

        if(bestP < 0){
            System.out.println("Error calculating time allocation. Allocation not found for time "+responseTimeMillis);
        }
        if(!perceptsAlloc.containsKey(bestP)){
            System.out.println("Error calculating perception time allocation. Allocation not found for time "+bestP);
        }

        System.out.println("b:"+beliefQuality(perceptionAllocation.getFirst()));
        System.out.println("m:"+messageQuality(perceptionAllocation.getFirst()));
        double bestQualP = perceptsQuality.get(bestP);
        double bestQualD = deliberationQuality(bestD,bestQualP);
        System.out.println("d:"+bestQualD);
        System.out.println("a:"+actionQuality(bestA,bestQualD));


        allocationTimeMap = new HashMap<>();
        allocationTimeMap.put("perception",Long.valueOf(perceptionAllocation.getFirst())*1000);
        allocationTimeMap.put("message",Long.valueOf(perceptionAllocation.getSecond())*1000);
        allocationTimeMap.put("deliberation",Long.valueOf(bestD)*1000);
        allocationTimeMap.put("action",Long.valueOf(bestA)*1000);
        printAllocation();
    }


    private double perceptionQuality(int timeAllocated){
        return perceptsQuality.get(timeAllocated);
    }

    private double deliberationQuality(int timeAllocated, double inputQuality){
        if(inputQuality<=0){
            return 0;
        }
        double quality = timeAllocated/meanTime.get("deliberate")/(maxOccurrence.get("deliberate")*inputQuality);
        if(quality>1){
            quality=1;
        }
        return quality * inputQuality;
    }

    private double actionQuality(int timeAllocated, double inputQuality){
        if(inputQuality<=0){
            return 0;
        }
        double[] knots = psfActionOccurrence.getKnots();
        double actions = timeAllocated/meanTime.get("act");
        double quality = 0;
        if(actions < knots[0]){
            return 0;
        }else if(!psfActionOccurrence.isValidPoint(actions)){
            quality=1;
        }else {
            quality = psfActionOccurrence.value(actions) * (inputQuality);
        }
        if(quality>1){
            quality=1;
        }
        return quality * inputQuality;
    }

    private HashMap<Integer, Pair<Integer,Integer>> perceptsAlloc = new HashMap<>();
    private HashMap<Integer, Double> perceptsQuality = new HashMap<>();
    private void calculatePerceptionAllocation(long maximumTime){
        perceptsAlloc.put(0,new Pair<>(0,0));

        for (int i = 1; i <= maximumTime; i++) {
            Pair<Integer,Integer> previous = perceptsAlloc.get(i-1);
            double currentBelQuality = beliefQuality(previous.getFirst());
            double currentMesQuality = messageQuality(previous.getSecond());

            double futureBelQuality = beliefQuality(previous.getFirst()+1);
            double futureMesQuality = messageQuality(previous.getSecond()+1);

            double qualityBel = futureBelQuality*currentMesQuality;
            double qualityMes = futureMesQuality*currentBelQuality;
            if(qualityBel>=qualityMes){
                perceptsAlloc.put(i,new Pair<>(previous.getFirst()+1, previous.getSecond()));
                perceptsQuality.put(i,qualityBel);
            }else{
                perceptsAlloc.put(i,new Pair<>(previous.getFirst(), previous.getSecond()+1));
                perceptsQuality.put(i,qualityMes);
            }
        }
    }

    private double messageQuality(int allocTime){
        double messageTime = meanTime.get("message");
        double messageOccurrence = maxOccurrence.get("message");
        double timeCheckMail = setupTime.get("message");
        double quality = (allocTime-timeCheckMail)/messageTime/messageOccurrence;
        if(quality > 1) return 1;
        if(quality < 0) return 0;
        return quality;
    }

    private double beliefQuality(int allocTime){
        double beliefTime = meanTime.get("belief");
        double beliefOccurrence = maxOccurrence.get("belief");
        double timeClearPercepts = setupTime.get("belief");
        double quality = (allocTime-timeClearPercepts)/beliefTime/beliefOccurrence;
        if(quality > 1) return 1;
        if(quality < 0) return 0;
        return quality;
    }

    private void printAllocation(){
        System.out.println("perception "+ allocationTimeMap.get("perception"));
        System.out.println("message "+ allocationTimeMap.get("message"));
        System.out.println("deliberation "+ allocationTimeMap.get("deliberation"));
        System.out.println("action "+ allocationTimeMap.get("action"));
    }

}

